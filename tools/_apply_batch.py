import tarfile

with tarfile.open('tools/_payload.b64', 'r:gz') as archive:
    archive.extractall('.')
