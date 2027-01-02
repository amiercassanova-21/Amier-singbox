# Dua server langganan dan tujuh penerus SOCKS yang mencatat tujuan tiap koneksi. Akun pertama sengaja lambat.
import asyncio,os,time
U='11111111-1111-1111-1111-111111111111'
def s(i,n): return f'socks://10.0.2.2:{1080+i}#{n}'
A=[s(1,'Admin%2001'),s(2,'Admin%2002'),s(3,'Admin%2002'),f'vless://{U}@10.0.2.2:9?type=xhttp&security=tls&path=/x#Admin%2003']
B=[s(4,'Admin%2001'),s(5,'Admin%2002'),f'vless://{U}@10.0.2.2:9?type=ws&security=tls&path=/v#Admin%2004',f'trojan://x@10.0.2.2:9?type=grpc&security=tls&serviceName=t#Admin%2004',f'vless://{U}@10.0.2.2:9?type=httpupgrade&security=tls&path=/v#Admin%2005']
def items(name):
    try: k=open('varian').read()
    except OSError: k='asli'
    if k=='ganti': return [s(6,'Baru%2001')] if name=='A' else [s(7,'Baru%2002')]
    if k=='urut' and name=='A': return [A[3].replace('path=/x','path=/y')]+A[:3]
    return A if name=='A' else B
log=open('jejak.txt','a',buffering=1)
def sub(name,_):
    async def h(r,w):
        try:
            await r.readuntil(b'\r\n\r\n')
            if os.path.exists('mati'+name): w.write(b'HTTP/1.1 503 X\r\nContent-Length: 0\r\nConnection: close\r\n\r\n')
            else:
                b='\n'.join(items(name)).encode(); w.write(b'HTTP/1.1 200 OK\r\nContent-Type: text/plain\r\nConnection: close\r\nContent-Length: %d\r\n\r\n'%len(b)+b)
            log.write(f'sub {name}\n'); await w.drain()
        except Exception: pass
        w.close()
    return h
def fwd(i):
    async def h(r,w):
        if os.path.exists(f'putus{i}'): await asyncio.sleep(40); w.close(); return
        try:
            r2,w2=await asyncio.open_connection('127.0.0.1',2080+i)
        except Exception: w.close(); return
        async def pipe(a,b,up):
            n=0
            try:
                while d:=await a.read(65536):
                    n+=1
                    if os.path.exists(f'putus{i}'): await asyncio.sleep(40); break
                    if up and n==2 and d[:1]==b'\5':
                        t=d[5:5+d[4]].decode('latin1') if d[3]==3 else '.'.join(map(str,d[4:8])) if d[3]==1 else 'v6'
                        log.write(f'{time.time():.0f} akun{i:02d} {t} cmd{d[1]}\n')
                    if up and i==1 and n<4: await asyncio.sleep(.35)
                    b.write(d); await b.drain()
            except Exception: pass
            b.close()
        await asyncio.gather(pipe(r,w2,1),pipe(r2,w,0))
    return h
async def main():
    await asyncio.start_server(sub('A',A),'0.0.0.0',8001); await asyncio.start_server(sub('B',B),'0.0.0.0',8002)
    for i in range(1,8): await asyncio.start_server(fwd(i),'0.0.0.0',1080+i)
    await asyncio.Event().wait()
asyncio.run(main())
