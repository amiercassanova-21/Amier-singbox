import zipfile,struct,collections,sys
z=zipfile.ZipFile(sys.argv[1]); g=collections.Counter(); r=collections.Counter()
for i in z.infolist():
    p=i.filename.split('/'); k=p[0] if p[0]!='lib' else i.filename
    g[k]+=i.compress_size; r[k]+=i.file_size
print("== isi"); 
for k,v in g.most_common(14): print(f"{v/1e6:7.2f} MB terkompres | {r[k]/1e6:7.2f} asli | {k}")
print("== berkas terbesar")
for i in sorted(z.infolist(),key=lambda i:-i.compress_size)[:14]: print(f"{i.compress_size/1e6:.2f} {i.filename}")
sz=collections.Counter(); n=collections.Counter()
def ul(b,o):
    v=s=0
    while 1:
        c=b[o]; o+=1; v|=(c&127)<<s; s+=7
        if c<128: return v,o
for f in z.namelist():
    if not(f.startswith('classes') and f.endswith('.dex')): continue
    b=z.read(f); U=lambda o:struct.unpack_from('<I',b,o)[0]
    so,to,cs,co=U(0x3c),U(0x44),U(0x60),U(0x64)
    def name(t):
        o=U(so+4*U(to+4*t)); _,o=ul(b,o); e=b.index(b'\0',o); return b[o:e].decode('utf8','replace')[1:-1]
    for c in range(cs):
        base=co+32*c; nm=name(U(base)); d=U(base+24); t=32
        if d:
            o=d; cnt=[]
            for _ in range(4): v,o=ul(b,o); cnt.append(v)
            s0=d
            for _ in range(cnt[0]+cnt[1]):
                _,o=ul(b,o);_,o=ul(b,o)
            for _ in range(cnt[2]+cnt[3]):
                _,o=ul(b,o);_,o=ul(b,o);cd,o=ul(b,o)
                if cd: t+=16+2*U(cd+12)
            t+=o-s0
        p=nm.split('/'); k='/'.join(p[:4]) if p[0]=='io' and 'sagernet' in nm else '/'.join(p[:3])
        sz[k]+=t; n[k]+=1
print("== dex per paket (kode+struktur)")
for k,v in sz.most_common(32): print(f"{v/1e3:8.0f} KB {n[k]:6d} kelas {k}")
print(sum(sz.values())/1e6, sum(n.values()))
