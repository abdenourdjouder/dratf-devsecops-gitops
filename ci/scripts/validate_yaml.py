#!/usr/bin/env python3
from pathlib import Path
import json
import xml.etree.ElementTree as ET

try:
    import yaml
except ImportError as exc:
    raise SystemExit("PyYAML is required; install it with the lab tooling image") from exc


class UniqueKeyLoader(yaml.SafeLoader):
    pass


def construct_mapping(loader, node, deep=False):
    mapping = {}
    for key_node, value_node in node.value:
        key = loader.construct_object(key_node, deep=deep)
        if key in mapping:
            raise ValueError(f"duplicate key {key!r} at line {key_node.start_mark.line + 1}")
        mapping[key] = loader.construct_object(value_node, deep=deep)
    return mapping


UniqueKeyLoader.add_constructor(
    yaml.resolver.BaseResolver.DEFAULT_MAPPING_TAG, construct_mapping
)

errors=[]
ignored_directories = {'.git', '.reference-source', 'node_modules', 'target', 'dist', '.tools'}
for path in Path('.').rglob('*'):
    if not path.is_file() or any(part in ignored_directories for part in path.parts):
        continue
    try:
        if path.suffix in {'.yaml', '.yml'} and 'templates' not in path.parts:
            list(yaml.load_all(path.read_text(), Loader=UniqueKeyLoader))
        elif path.suffix == '.json':
            json.loads(path.read_text())
        elif path.name == 'pom.xml':
            ET.parse(path)
    except Exception as exc:
        errors.append(f'{path}: {exc}')
if errors:
    raise SystemExit("\n".join(errors))
print('JSON, XML, and non-template YAML syntax valid')
