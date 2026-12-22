"""Reject incomplete or inconsistent Directory archives after Maven verify."""
from argparse import ArgumentParser
from io import BytesIO
from pathlib import Path
from xml.etree import ElementTree
from zipfile import ZipFile

parser = ArgumentParser(description=__doc__)
parser.add_argument('--leaflet2', action='store_true', help='Check the separate Leaflet 2 beta')
parser.add_argument('--release', action='store_true', help='Require a resolved Maven consumer POM')
args = parser.parse_args()
root = Path(__file__).resolve().parents[1]
pom = ElementTree.parse(root / 'pom.xml')
model = pom.getroot()
if args.leaflet2:
    model = next(p for p in pom.findall('{*}profiles/{*}profile') if p.findtext('{*}id') == 'leaflet2')
version = model.findtext('{*}properties/{*}revision')
engine = model.findtext('{*}properties/{*}engine')
if args.leaflet2 != ('-beta.' in version) or engine != ('leaflet2' if args.leaflet2 else 'leaflet1'):
    raise ValueError(f'Engine and release channel disagree for {version}')
artifact = pom.findtext('{*}artifactId')
base = f'{artifact}-{version}'
if 'SNAPSHOT' in version:
    raise ValueError('Directory accepts release versions only')
with ZipFile(root / 'target' / f'{base}-directory.zip') as archive:
    expected = {'README.md', 'LICENSE', 'META-INF/MANIFEST.MF',
                f'{base}.jar', f'{base}-sources.jar', f'{base}-javadoc.jar'}
    files = [entry.filename for entry in archive.infolist() if not entry.is_dir()]
    if sorted(files) != sorted(expected) or archive.testzip() is not None:
        raise ValueError(archive.namelist())
    manifest = archive.read('META-INF/MANIFEST.MF').decode()
    for entry in ['Vaadin-Package-Version: 1', 'Vaadin-Addon-Name: Leaflet4Vaadin',
                  'Vaadin-Addon-License: Apache-2.0', f'Vaadin-Addon: {base}.jar', f'Implementation-Version: {version}']:
        if entry not in manifest.splitlines():
            raise ValueError(f'Missing manifest entry {entry}')
    with ZipFile(BytesIO(archive.read(f'{base}.jar'))) as jar:
        inner = jar.read('META-INF/MANIFEST.MF').decode().splitlines()
        for entry in ['Vaadin-Package-Version: 1', f'Implementation-Version: {version}',
                      'Implementation-Title: Leaflet4Vaadin']:
            if entry not in inner:
                raise ValueError(f'Missing nested JAR manifest entry {entry}')
        frontend = 'META-INF/resources/frontend/leaflet4vaadin'
        for name in ['leaflet-engine.js', 'draw-toolbar.js']:
            path = f'{frontend}/{name}'
            if jar.read(path) != (root / 'src' / engine / 'resources' / path).read_bytes():
                raise ValueError(f'Wrong {engine} adapter in {path}')
        runtime = 'com/vaadin/addon/leaflet4vaadin/LeafletRuntime'
        npm = b'2.0.0-beta.6' if args.leaflet2 else b'1.9.4'
        if npm not in jar.read(runtime + '.class'):
            raise ValueError('Wrong Leaflet npm version')
        if args.release:
            descriptor = f'META-INF/maven/com.vaadin/{artifact}/pom.xml'
            for data in [jar.read(descriptor), (root / '.flattened-pom.xml').read_bytes()]:
                project = ElementTree.fromstring(data)
                if [project.findtext('{*}' + key) for key in ('groupId', 'artifactId', 'version')] != [
                        'com.vaadin', artifact, version]:
                    raise ValueError('Unexpected or unresolved release coordinates')
        for path in ['com/vaadin/addon/leaflet4vaadin/LeafletMap.class',
                     'META-INF/resources/frontend/leaflet4vaadin/leaflet-map.js',
                     'META-INF/resources/frontend/leaflet4vaadin/leaflet-engine.js',
                     'META-INF/resources/frontend/leaflet4vaadin/draw-toolbar.js',
                     'META-INF/resources/frontend/leaflet4vaadin/map-tools.js',
                     'META-INF/resources/frontend/leaflet4vaadin/leaflet-map.css',
                     f'META-INF/maven/com.vaadin/{artifact}/pom.xml']:
            if not jar.read(path):
                raise ValueError(f'Empty resource {path}')
    with ZipFile(BytesIO(archive.read(f'{base}-sources.jar'))) as sources:
        sources.getinfo('com/vaadin/addon/leaflet4vaadin/LeafletMap.java')
        source = runtime + '.java'
        if sources.read(source) != (root / 'src' / engine / 'java' / source).read_bytes():
            raise ValueError('Mismatched Leaflet runtime source')
    with ZipFile(BytesIO(archive.read(f'{base}-javadoc.jar'))) as javadoc:
        javadoc.getinfo('com/vaadin/addon/leaflet4vaadin/LeafletMap.html')
print(f'Verified {base} Directory ZIP, Maven metadata, frontend, sources and Javadoc')
