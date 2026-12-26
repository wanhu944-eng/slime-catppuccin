from pathlib import Path
import sys,zipfile,subprocess as sp,os,json,shutil,tempfile
root=Path(__file__).resolve().parent
inst=Path(sys.argv[1]).resolve()
lib=inst.parent.parent/'libraries'
data=json.loads((inst/(inst.name+'.json')).read_text(encoding="utf-8-sig"))

version=next((x['name'].split(':')[2] for x in data["libraries"] if x['name'].startswith('net.fabricmc:intermediary:')),inst.name.split('-')[0])
if len(sys.argv)>3 and version!=sys.argv[3]:raise SystemExit("Instance version mismatch")
if version not in ('1.21.1','1.21.4','1.21.11'):raise SystemExit('Expected Minecraft 1.21.1, 1.21.4 or 1.21.11')
cp=[next((inst/'.fabric/remappedJars').glob('minecraft-'+version+'-*/client-intermediary.jar'))]
sf=Path(sys.argv[2]).resolve() if len(sys.argv)>2 else next((inst/'mods').glob('SlimefunHelper*.jar'))
with zipfile.ZipFile(sf) as z: sfmeta=json.loads(z.read('fabric.mod.json'))
if sfmeta['id']!='slimefunhelper' or sfmeta['depends']['minecraft']!=version:raise SystemExit('SlimefunHelper target mismatch')
if not sfmeta['version'].startswith('1.2.2.4'):raise SystemExit('The compile-time dependency is SlimefunHelper 1.2.2.4')
cp.append(sf)
for item in data['libraries']:
 g,a,v,*ext=item['name'].split(':')
 file=lib/g.replace('.','/')/a/v/('-'.join([a,v]+ext)+'.jar')
 if file.is_file():cp.append(file)
folder=root.parent/'build'
folder.mkdir(exist_ok=True)
argfile=folder/('compile-'+version+'.args')
argfile.write_text('-classpath "'+os.pathsep.join(p.as_posix() for p in cp)+'"',encoding='utf8')
with tempfile.TemporaryDirectory(dir=folder) as td:
 out=Path(td)
 roots=[root/'shared',root/'src',root/'adapters'/version]
 if version in ('1.21.1','1.21.4'):roots.append(root/'adapters'/'legacy')
 sources=[src for base in roots for src in sorted(base.rglob('*.java'))]
 sp.run(['javac','-J-Duser.language=en','-proc:none','--release','21','-encoding','UTF-8','@'+str(argfile),'-d',td,*map(str,sources)],check=True)
 resources=root/'resources'
 meta=json.loads((resources/'fabric.mod.json').read_text(encoding='utf8'))
 meta['version']=meta['version'].split('+')[0]+'+mc'+version
 meta['depends']['minecraft']=version
 mixins=json.loads((resources/'slime-ui.mixins.json').read_text(encoding='utf8'))
 meta['name']='Slime • Catppuccin Standalone '+version
 target=folder/('slime-catppuccin-standalone-'+meta['version']+'.jar')
 stage=out/'artifact.tmp'
 with zipfile.ZipFile(stage,'w',compression=zipfile.ZIP_DEFLATED) as z:
  for d in (resources,out):
   for f in sorted(d.rglob('*')):
    if f.is_file() and f!=stage:
     zi=zipfile.ZipInfo(f.relative_to(d).as_posix(),date_time=(2026,12,26,0,0,0))
     data=f.read_bytes()
     if zi.filename=='fabric.mod.json':data=json.dumps(meta,ensure_ascii=False,indent=2).encode()
     if zi.filename=='slime-ui.mixins.json':data=json.dumps(mixins,indent=2).encode()
     z.writestr(zi,data,compress_type=zipfile.ZIP_DEFLATED)
 stage.replace(target)
 print(target)
