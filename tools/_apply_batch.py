import pathlib
import subprocess
import sys
import tarfile

with tarfile.open('tools/_payload.b64', 'r:gz') as archive:
    archive.extractall('.')
subprocess.check_call([sys.executable, 'tools/gen_api_specs.py'])
