from pathlib import Path
import sys,zipfile,subprocess as sp,os,json,shutil,tempfile
root=Path(__file__).resolve().parent
inst=Path(sys.argv[1]).resolve()
lib=inst.parent.parent/'libraries'
data=json.loads((inst/(inst.name+'.json')).read_text(encoding="utf-8-sig"))

version=data.get('id') if data.get('id') in ('1.21.11','1.21.4','1.21.1') else inst.name.split('-')[0]
if len(sys.argv)>3:version=sys.argv[3]
assert version in ('1.21.11','1.21.4','1.21.1')
cp=[next((inst/'.fabric/remappedJars').glob('minecraft-'+version+'-*/client-intermediary.jar'))]
modern=version=='1.21.11'
if modern:
 for pat in ('catppuccin-*.jar','meteor-client-*.jar'):
  cp.append(next((inst/'mods').glob(pat)))
sf=Path(sys.argv[2]).resolve() if len(sys.argv)>2 else next((inst/'mods').glob('SlimefunHelper*.jar'))
with zipfile.ZipFile(sf) as z: sfmeta=json.loads(z.read('fabric.mod.json'))
assert sfmeta['id']=='slimefunhelper' and sfmeta['depends']['minecraft']==version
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
 sources=sorted((root/'shared').rglob('*.java'))+sorted((root/('src' if modern else 'portable')).rglob('*.java'))
 extra=root/'adapters'/version
 if extra.exists(): sources.extend(sorted(extra.rglob('*.java')))
 sp.run(['javac','-J-Duser.language=en','-proc:none','--release','21','-encoding','UTF-8','@'+str(argfile),'-d',td,*map(str,sources)],check=True)
 resources=root/'resources'
 meta=json.loads((resources/'fabric.mod.json').read_text(encoding='utf8'))
 meta['version']=meta['version'].split('+')[0]+'+mc'+version
 meta['depends']['minecraft']=version
 mixins=json.loads((resources/'slime-ui.mixins.json').read_text(encoding='utf8'))
 if not modern:
  for key in ['meteor-client','catppuccin-addon']:meta['depends'].pop(key)
  mixins['client'].remove('FeedbackMixin')
  # Slime 1.2.2.1 and .2 lack Indigo refmap entries on these game versions.
  # Reject those combinations at dependency resolution, before renderer init.
  meta['depends']['slimefunhelper']=['1.1.7.2','>=1.2.1.1 <=1.2.1.3','>=1.2.2.3 <=1.2.2.6']
 target=folder/('slime-catppuccin-'+meta['version']+'.jar')
 stage=out/'artifact.tmp'
 with zipfile.ZipFile(stage,'w',compression=zipfile.ZIP_DEFLATED) as z:
  for d in (resources,out):
   for f in sorted(d.rglob('*')):
    if f.is_file() and f!=stage:
     zi=zipfile.ZipInfo(f.relative_to(d).as_posix(),date_time=(2026,12,21,0,0,0))
     data=f.read_bytes()
     if zi.filename=='fabric.mod.json':data=json.dumps(meta,ensure_ascii=False,indent=2).encode()
     if zi.filename=='slime-ui.mixins.json':data=json.dumps(mixins,indent=2).encode()
     z.writestr(zi,data,compress_type=zipfile.ZIP_DEFLATED)
 stage.replace(target)
 print(target)
