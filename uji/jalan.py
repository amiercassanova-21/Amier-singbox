import subprocess,re,time,os,xml.etree.ElementTree as ET,sys,glob
os.makedirs('out',exist_ok=True)
def sh(*a,t=60):
    try: return subprocess.run(['adb',*a],capture_output=True,text=True,timeout=t).stdout
    except subprocess.TimeoutExpired: return ''
P=[l[8:].strip() for l in sh('shell','pm','list','packages').splitlines() if 'amier' in l or 'singbox' in l][0]; print('paket',P)
def dump():
    for _ in range(3):
        sh('shell','rm','-f','/sdcard/u.xml'); sh('shell','uiautomator','dump','/sdcard/u.xml'); x=sh('shell','cat','/sdcard/u.xml')
        if x.startswith('<?xml'): return ET.fromstring(x)
        time.sleep(1)
    print('  adb:',sh('devices').split('\n')[1:3], subprocess.run('tail -3 emu.log; pgrep -c qemu; free -m | sed -n 2p',shell=True,capture_output=True,text=True).stdout)
def find(t,exact=False):
    r=dump()
    if r is None: print('  dump gagal'); return None
    for n in r.iter('node'):
        for k in ('text','content-desc'):
            v=n.get(k) or ''
            if (v.lower()==t.lower() if exact else t.lower() in v.lower()):
                b=list(map(int,re.findall(r'\d+',n.get('bounds')))); return ((b[0]+b[2])//2,(b[1]+b[3])//2)
def tap(t,exact=False,wait=2,tries=1):
    for _ in range(tries):
        p=find(t,exact)
        if p: sh('shell','input','tap',str(p[0]),str(p[1])); time.sleep(wait); return True
        time.sleep(2)
    print('TIDAK ADA:',t); return False
def texts():
    r=dump(); print('  LAYAR:',[n.get('text') or n.get('content-desc') for n in r.iter('node') if n.get('text') or n.get('content-desc')][:70] if r is not None else None)
n=0
def shot(name):
    global n; n+=1
    d=subprocess.run(['adb','exec-out','screencap','-p'],capture_output=True).stdout; open(f'out/{n:02d}-{name}.png','wb').write(d); print('shot',name); texts()
def back(): sh('shell','input','keyevent','4'); time.sleep(1.5)
def swipe(d=900): sh('shell','input','swipe','540',str(1700),'540',str(1700-d),'400'); time.sleep(1.2)
def start(): print(sh('shell','am','start','-W','-n',f'{P}/io.nekohasekai.sagernet.ui.MainActivity')); time.sleep(4)
start(); time.sleep(15); shot('mulai'); texts(); print(sh('logcat','-d','-b','crash')[-3000:])
for _ in range(14):
    if find('Pemakaian data') or find('Data usage'): break
    if not (tap('Lewati') or tap('Selesai') or tap('Mulai',True) or tap('Lengkapi') or tap('Lanjut') or tap('Izinkan') or tap('Allow')): back()
shot('beranda-putus')
if not (find('Pemakaian data') or find('Data usage')): sys.exit('beranda tidak tercapai')
def ok():
    for _ in range(3):
        if not any(find(t,True) and tap(t,True,2) for t in ('OKE','OK')): break
def home():
    for _ in range(6):
        if find('Beranda',True) and find('Alat',True): return
        back()
    start()
def buka(*hosts):
    return [subprocess.Popen(['adb','shell',f'(printf "GET / HTTP/1.1\\r\\nHost: {h}\\r\\n\\r\\n"; sleep 25) | nc {h} 80 | head -1'],stdout=subprocess.PIPE,text=True) for h in hosts]
def hasil(ps):
    for p in ps:
        try: print('  jawaban:',p.communicate(timeout=60)[0].strip()[:40])
        except Exception as e: print('  jawaban: gagal',type(e).__name__)
def rekap(judul,awal):
    from collections import Counter
    print('JEJAK',judul)
    for k,v in sorted(Counter(tuple(x.split()[1:3]) for x in jejak()[awal:] if 'akun' in x).items()): print('  >',v,*k)
def jejak(): return open('jejak.txt').read().splitlines()
import urllib.parse as U
link=U.quote('http://10.0.2.2:8001/s#XL\nhttp://10.0.2.2:8002/s',safe='')
sh('shell','am','start','-W','-a','android.intent.action.VIEW','-d',f'"sn://subscription?url={link}&name=Uji"','-n',f'{P}/io.nekohasekai.sagernet.ui.MainActivity'); time.sleep(3); shot('impor-langganan')
for _ in range(4):
    if not (tap('Ya',True,3) or tap('Impor',True,3) or tap('OK',True,3)): break
time.sleep(4); shot('impor-selesai')
ok(); home()
def jml(): return sum('akun' in x for x in jejak())
def jar(): print('  jaringan:',[l.strip()[:150] for l in sh('shell','dumpsys','connectivity').splitlines() if 'NetworkAgentInfo{' in l or 'Active default' in l][:6])
def wifi(on): sh('shell','svc','wifi','enable' if on else 'disable'); print('WIFI',on,f'{time.time():.0f}')
H=('example.com','neverssl.com','example.org','info.cern.ch','example.net','httpforever.com')
def periksa(judul,harus,diam=0):
    a=jml(); hasil(buka(*H)); time.sleep(diam); b=jml(); print('PERIKSA',judul,'akun dipakai:',b-a,'BENAR' if (b>a)==harus else 'SALAH'); rekap(judul,len(jejak())-(b-a) if b>a else len(jejak()))

import threading
DB=f'/data/data/{P}/databases/'
def sql(q):
    for base in (DB,f'/data/user_de/0/{P}/databases/'):
        o=sh('shell',f'sqlite3 {base}sager_net.db "{q}"')
        if o.strip(): return o.strip()
    return ''
def kuota(): return int(sql('select coalesce(sum(rx+tx),0) from daily_usage') or 0)
def vpn(): return any('VPN CONNECTED' in l or ('type: VPN' in l and 'CONNECTED' in l) for l in sh('shell','dumpsys','connectivity').splitlines() if 'NetworkAgentInfo{' in l)
def nama():
    return sql('select hex(0)||id||char(124)||status||char(124)||userOrder from proxy_entities order by groupId,userOrder').splitlines()
def akun(awal):
    return sorted({x.split()[1] for x in jejak()[awal:] if 'akun' in x})
def grup():
    home(); tap('Alat',True)
    for _ in range(5):
        if find('Kelola profil'): break
        swipe(700)
    tap('Kelola profil',wait=4)
def perbarui():
    grup(); tap('Perbarui semua langganan',True,3); tap('Ya',True,12); shot('perbarui-grup'); ok()

def has(t): return bool(find(t))
def cek(j,b,x=''): print('CEK',j,'BENAR' if b else 'SALAH',x)
def tx(): return sql('select id,tx+rx from proxy_entities order by id').split()
def setk(k,v): # preferensi di database konfigurasi
    pass
def sakelar(): sh('shell','am','start','-n',f'{P}/io.nekohasekai.sagernet.QuickToggleShortcut','-a','android.intent.action.MAIN')
def pengaturan(t,n=7):
    home(); tap('Alat',True)
    for _ in range(4):
        if find('Pengaturan',True): break
        swipe(1000)
    tap('Pengaturan',True,4)
    for _ in range(n):
        if find(t): return True
        swipe(700)
    return False
def unduh():
    hasil(buka(*H))
print('DB:',sh('shell','ls',DB).split(), 'akun', sql('select count(*) from proxy_entities'))
sh('shell','svc','data','enable'); wifi(False); time.sleep(12)
home(); tap('Proxy',True,3); tap('Mode pemilihan',wait=2); tap('Ping Stabil',True,4)
# B: layar pilihan
pengaturan('Tes ping otomatis'); shot('pengaturan-ping'); tap('Tes ping otomatis',True,3); shot('pilihan-ping'); cek('bawaan Hemat',has('Hemat (disarankan)')); back()
# sambung, pakai data, kuota hidup
home(); tap('Beranda',True,2); tap('Sambung',True,5); ok(); time.sleep(20); k0=kuota(); unduh(); time.sleep(14); k1=kuota(); cek('kuota naik',k1>k0,(k0,k1)); home(); tap('Beranda',True,3); shot('beranda-pakai')
# B: diam 60 dtk, hitung tes dari tiap mode
def tes(): return sum('www.gstatic.com' in x and 'akun' in x for x in jejak())
def diam(judul,d=180):
    time.sleep(45); a=tes(); q=kuota(); time.sleep(d); n=tes()-a; print('TES PING',judul,n,'per',d,'dtk, kuota +',kuota()-q); return n
sh('shell','svc','power','stayon','true')
hemat=diam('Hemat')
def pilih(l):
    pengaturan('Tes ping otomatis'); tap('Tes ping otomatis',True,3); tap(l,wait=2); shot('pilih-'+l[:6]); tap('OK',True,2) or back(); home(); tap('Beranda',True,2); time.sleep(25)
r=sql('select id,name from proxy_entities where id=(select id from proxy_entities limit 1)')
pilih('Selalu mengetes'); normal=diam('Normal'); cek('Hemat lebih sedikit dari Normal',hemat<normal,(hemat,normal))
pilih('Jarang mengetes'); extra=diam('Sangat hemat'); cek('Sangat hemat <= Hemat',extra<=hemat,(extra,hemat))
pilih('Tidak mengetes saat')
# server aktif mati saat Hemat: berapa lama sampai pindah
import collections
def aktif(): 
    l=[x.split()[1] for x in jejak() if 'akun' in x]; return l[-1]
unduh(); ak=aktif(); no=int(ak[4:]); print('aktif',ak); a=len(jejak()); t0=time.time(); open(f'putus{no}','w').close()
pindah=None
while time.time()-t0<120:
    buka('example.com'); time.sleep(3)
    b=[x for x in jejak()[a:] if 'akun' in x and 'example.com' in x and x.split()[1]!=ak]
    if b: pindah=time.time()-t0; break
print('PINDAH setelah',pindah); cek('server mati diganti < 60 dtk',pindah is not None and pindah<60,pindah); os.remove(f'putus{no}'); shot('setelah-mati')
# Load Balance
def mode(m): home(); tap('Proxy',True,3); tap('Mode pemilihan',wait=2); tap(m,True,4); ok(); home(); tap('Beranda',True,2); time.sleep(20)
mode('Load Balance'); shot('lb'); lb=diam('LB Hemat'); cek('LB jalan',vpn()); unduh()
pilih('Selalu mengetes'); lbn=diam('LB Normal'); cek('LB Hemat < Normal',lb<lbn,(lb,lbn)); pilih('Tidak mengetes saat')
mode('Ping Stabil'); home(); tap('Beranda',True,2); tap('Putus',True,8)
def ubin():
    T=f'{P}/io.nekohasekai.sagernet.bg.TileService'
    sh('shell','cmd','statusbar','add-tile',T); time.sleep(2); sh('shell','cmd','statusbar','expand-settings'); time.sleep(5); shot('panel'); print('klik',sh('shell','cmd','statusbar','click-tile',T)); time.sleep(10)
ubin(); print('KONTROL ubin menyambung:',vpn()); sh('shell','cmd','statusbar','collapse')
if vpn(): start(); home(); tap('Beranda',True,2); tap('Putus',True,8)
# C: batas harian 1 MB, sudah terlampaui
home(); tap('Beranda',True,2); tap('Pemakaian data',wait=4)
for i in range(4):
    if find('Hitung data seluler saja'): break
    swipe(600)
shot('kuota')
tap('Batas harian',wait=3); r=dump(); e=[x for x in r.iter('node') if 'EditText' in x.get('class','')]
if e:
    c=list(map(int,re.findall(r'\d+',e[0].get('bounds')))); sh('shell','input','tap',str((c[0]+c[2])//2),str((c[1]+c[3])//2)); time.sleep(1); sh('shell','input','text','0.00001'); time.sleep(1); shot('isi-batas')
tap('Simpan',True,2) or tap('Oke',True,2) or tap('OK',True,2); shot('batas-terisi')
for i in range(4):
    if find('Putus otomatis'): break
    swipe(600)
tap('Putus otomatis',wait=2); shot('putus-nyala'); home()
tap('Beranda',True,2); print('kuota',kuota()); tap('Sambung',True,3); shot('tanya-beranda'); cek('tanya dari Beranda',has('Tetap sambung') and not vpn()); tap('Batal',True,4); cek('Batal tidak menyambung',not vpn())
sh('shell','input','keyevent','3'); sh('shell','am','force-stop',P); time.sleep(2); sakelar(); time.sleep(8); shot('tanya-widget'); cek('tanya dari widget, aplikasi tertutup',has('Tetap sambung') and not vpn())
tap('Tetap sambung',True,4); time.sleep(20); cek('Tetap sambung menyambung',vpn()); unduh(); time.sleep(75); unduh(); time.sleep(20); cek('tidak diputus lagi',vpn()); shot('tetap-tersambung')
home(); tap('Beranda',True,2); tap('Putus',True,8)
sh('shell','input','keyevent','3'); ubin(); shot('tanya-tile'); cek('tanya dari tile',has('Tetap sambung') and not vpn())
sh('shell','cmd','statusbar','collapse'); start(); tap('Batal',True,2)
# 3: gratis di WiFi, lalu keluar dari WiFi: harus diputus
print(sql('select 1'),sh('logcat','-c'))
home(); tap('Beranda',True,2); tap('Pemakaian data',wait=4)
for i in range(4):
    if find('Hitung data seluler saja'): break
    swipe(600)
tap('Hitung data seluler saja',True,2)
for _ in range(5): sh('shell','input','swipe','540','700','540','1700','300')
tap('Batas harian',wait=3); r=dump(); e=[x for x in r.iter('node') if 'EditText' in x.get('class','')]
c=list(map(int,re.findall(r'\d+',e[0].get('bounds')))); sh('shell','input','tap',str((c[0]+c[2])//2),str((c[1]+c[3])//2)); sh('shell','input','keyevent','123'); [sh('shell','input','keyevent','67') for _ in range(9)]; sh('shell','input','text','0.00002'); tap('Simpan',True,2); shot('batas-baru'); home()
wifi(True); time.sleep(15); sakelar(); time.sleep(20); cek('di WiFi tersambung tanpa ditanya',vpn()); unduh(); time.sleep(75); cek('di WiFi tidak diputus',vpn()); wifi(False); time.sleep(15); unduh()
t0=time.time()
while vpn() and time.time()-t0<150: unduh(); time.sleep(5)
cek('keluar WiFi: diputus',not vpn(),round(time.time()-t0)); sh('shell','cmd','statusbar','expand-notifications'); time.sleep(3); shot('notif-kuota'); sh('shell','cmd','statusbar','collapse')
print(sh('logcat','-d','-b','crash')[-2500:])
open('out/log.txt','w').write(sh('logcat','-d','-t','6000',t=120))
