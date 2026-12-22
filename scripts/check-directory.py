"""Reject incomplete or inconsistent Directory archives after Maven verify."""
from io import BytesIO
from pathlib import Path
from xml.etree import ElementTree
from zipfile import ZipFile

root = Path(__file__).resolve().parents[1]
pom = ElementTree.parse(root / 'pom.xml')
version = pom.findtext('{*}properties/{*}revision')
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
    with ZipFile(BytesIO(archive.read(f'{base}-javadoc.jar'))) as javadoc:
        javadoc.getinfo('com/vaadin/addon/leaflet4vaadin/LeafletMap.html')
print(f'Verified {base} Directory ZIP, Maven metadata, frontend, sources and Javadoc')
