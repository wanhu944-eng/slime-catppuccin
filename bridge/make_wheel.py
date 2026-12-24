"""Generate the original, dry mechanical detents used on module hover."""
from pathlib import Path
import subprocess, sys, json
import numpy as np

def synth(variant):
    rate=48000
    t=np.arange(1920)/rate
    rng=np.random.default_rng(2169+variant)
    # Two contacting surfaces, then a much quieter spring settling against its stop.
    # Slightly different excitation on each take, without an obvious melody.
    def strike(offset,tune):
        a=np.maximum(t-offset,0)
        phase=(a+.000082*(1-np.exp(-a/.00081)))*2*np.pi*tune
        y=np.zeros_like(t)
        for f,weight,decay in [(542,.21,.0032),(1164,.48,.0029),(1990,.72,.0024),
                               (3100,.59,.0028),(4054,.32,.0018),(5370,.14,.0014)]:
            y+=weight*np.cos(phase*f)*np.exp(-a/decay)
        noise=rng.standard_normal(len(a))
        fine=np.convolve(noise,[.08,.24,.36,.24,.08],'same')
        body=np.convolve(noise,np.hanning(23)/11,'same')
        y+=1.0*(fine-body)*np.exp(-a/.0019)
        return y*(1-np.exp(-a/.000078))
    tune=(1.,1.012,.993)[variant]
    x=strike(.0006,tune)+.18*strike(.00285+variant*.00008,1.13*tune)+.05*strike(.00652,.887*tune)
    x*=np.minimum(1,(t[-1]-t)/.015)**2
    x=np.tanh(.69*x)
    x-=np.mean(x)
    x*=min(.72/np.max(np.abs(x)),.113/np.sqrt(np.mean(x*x)))
    return x.astype('<f4')

def generate(ffmpeg):
    assets=Path(__file__).resolve().parent/'resources/assets/slime_catppuccin_bridge'
    manifest=assets/'sounds.json'
    data=json.loads(manifest.read_text(encoding='utf8'))
    variants=[]
    for i in range(3):
        name='wheel_'+str(i)
        output=assets/('sounds/ui/'+name+'.ogg')
        subprocess.run([ffmpeg,'-v','error','-y','-f','f32le','-ar','48000','-ac','1','-i','pipe:0',
                        '-map_metadata','-1','-c:a','libvorbis','-q:a','8',str(output)],
                        input=synth(i).tobytes(),check=True)
        samples=np.frombuffer(subprocess.run([ffmpeg,'-v','error','-i',str(output),'-f','f32le','pipe:1'],
            capture_output=True,check=True).stdout,dtype='<f4')
        rms=np.sqrt(np.mean(samples*samples))
        peak=np.max(abs(samples))
        energy=np.cumsum(samples**2)
        ms=np.searchsorted(energy,.99*energy[-1])/48
        print(name,'len',len(samples),'peak',round(float(peak),3),'rms',round(float(rms),3),'99% energy in',round(float(ms),2),'ms')
        assert .08<rms<.19 and .3<peak<.96 and ms<17
        variants.append({'name':'slime_catppuccin_bridge:ui/'+name,'preload':True})
    data['ui.wheel']={'sounds':variants}
    manifest.write_text(json.dumps(data,indent=2)+'\n',encoding='utf8')
if __name__=='__main__':generate(sys.argv[1] if len(sys.argv)>1 else 'ffmpeg')
