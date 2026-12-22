const assert = require('node:assert/strict');
const {chromium, webkit} = require('playwright');

async function probe(engine, mobile, expected) {
  const browser = await engine.launch();
  const page = await browser.newPage(mobile
    ? {viewport: {width: 390, height: 844}, isMobile: true, hasTouch: true}
    : {viewport: {width: 1050, height: 760}});
  const errors = [];
  page.on('pageerror', e => { errors.push(e.message); console.error(e); });
  page.on('console', m => { if (m.type() === 'error') console.error(m.text()); });
  page.setDefaultTimeout(15000);
  try {
    // Check that the actual runtime matches the one declared by the Java artifact.
    await page.addInitScript(() => document.addEventListener('leaflet-ready', e => {
      window.probe = e.detail;
    }, true));
    await page.route('**/sample.mp4', r => r.fulfill({status: 204}));
    const svg = body => ({contentType:'image/svg+xml',
      body:'<svg xmlns="http://www.w3.org/2000/svg" width="24" height="36">' + body + '</svg>'});
    await page.route('**/arrow.svg', r => r.fulfill(svg('<path d="M12 0L24 30H0Z"/>')));
    let wms = false;
    await page.route('**/wms?**', r => {
      const params = new URL(r.request().url().toLowerCase()).searchParams;
      wms ||= params.get('layers') === 'trails' && params.has('bbox');
      return r.fulfill(svg(''));
    });
    await page.goto('http://127.0.0.1:8181/');
    const status = text => page.locator('#event').filter({hasText:text}).waitFor();
    await status(expected);
    assert.equal(await page.evaluate(() => window.probe.leaflet.version), expected);
    const legacy = expected.startsWith('1.');
    assert.equal(await page.evaluate(() => !!window.probe.leaflet.markerClusterGroup), legacy);
    assert.equal(await page.evaluate(() => !!window.probe.leaflet.heatLayer), legacy);
    const visible = selector => page.locator(selector).first().waitFor();
    const button = name => page.getByRole('button', {name, exact:true}).click();
    await visible('.leaflet-control-layers');
    await visible('.leaflet-control-scale');
    await visible('.l4v-legend li');
    assert.equal(await page.locator('.l4v-legend li').textContent(), '<path>');
    const coordinates = page.locator('.l4v-coordinates');
    assert.match(await coordinates.textContent(), /^-?0\.000, -?0\.000$/);
    const path = await page.locator('.leaflet-overlay-pane svg path').first().getAttribute('d');
    assert.equal(path.match(/M/gi)?.length, 2, 'GPX track must keep its two legs separate');
    assert.ok(await page.locator('video').evaluate(v => v.controls && v.loop && !v.autoplay && v.muted));
    const pin = page.locator('.l4v-pin');
    assert.ok(await pin.evaluate(node => {
      const {x, y, width, height} = node.getBoundingClientRect();
      const host = node.closest('.l4v-surface').getBoundingClientRect();
      if (Math.abs(x + width / 2 - host.x - host.width / 2) > 1 ||
          Math.abs(y + height / 2 - host.y - host.height / 2) > 1) return false;
      const css = getComputedStyle(node.firstElementChild.style.rotate ? node.firstElementChild : node);
      return css.rotate === '45deg' || Math.abs(new DOMMatrix(css.transform).b - Math.SQRT1_2) < .001;
    }), 'rotation must preserve the marker’s geographic position');
    const dismiss = async text => {
      const popup = page.locator('.leaflet-popup').filter({hasText:text});
      await popup.getByRole('button', {name:'Dismiss details', exact:true}).click();
    };
    await pin.click();
    await status('Clicked');
    await dismiss('Centre');
    const arrow = page.locator('.leaflet-marker-pane [aria-label="Heading"]');
    await arrow.click();
    await dismiss('East');
    await page.locator('.leaflet-popup').first().waitFor({state:'detached'});
    assert.ok(wms, 'a WMS request must include the layer and bounds');
    await button('Line');
    const surface = page.locator('.l4v-surface');
    await surface.click({position: {x: 90, y: 170}});
    await visible('.l4v-vertex');
    await button('Hide');
    await coordinates.waitFor({state:'detached'});
    assert.equal(await page.locator('.l4v-legend').count(), 0);
    await button('Show');
    await coordinates.waitFor();
    assert.equal(await page.locator('.l4v-legend').count(), 1);
    await surface.click({position: {x: 190, y: 150}});
    if (!mobile) assert.doesNotMatch(await coordinates.textContent(), /^-?0\.000, -?0\.000$/);
    await button('Finish');
    await status('Drawn');
    if (legacy) {
      await button('Toolbar');
      await visible('.leaflet-draw-toolbar');
    }
    assert.deepEqual(errors, []);
    console.log(expected, engine.name(), 'OK');
  } catch (error) {
    console.error((await page.locator('body').innerText()).slice(0, 500));
    throw error;
  } finally {
    await browser.close();
  }
}

(async () => {
  for (const engine of [chromium, webkit]) await probe(engine, engine === webkit, process.argv[2]);
})().catch(error => { console.error(error); process.exitCode = 1; });
