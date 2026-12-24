"""Optional regeneration of the bundled mono Vorbis cues. Needs NumPy and FFmpeg."""
from pathlib import Path
import numpy as np
import wave, subprocess, json, sys
base=Path(__file__).resolve().parent
assets=base/'resources/assets/slime_catppuccin_bridge'
(assets/'sounds/ui').mkdir(parents=True,exist_ok=True)
ffmpeg=sys.argv[1] if len(sys.argv)>1 else 'ffmpeg'
rate=48000
def time(n):return np.arange(round(n*rate))/rate
rng=np.random.default_rng(31631)
def note(style,f,t):
    a=np.maximum(t,0)
    # The transients and partials differ with the material.
    if style=='glass':
        partials=[(1,1,.037),(2.006,.145,.021),(3.29,.094,.019),(4.42,.028,.010)]
        attack=.0017
        phase=f*(a+.00036*(1-np.exp(-a/.0035)))
        tick=.026
    elif style=='wood':
        partials=[(1,1,.021),(1.47,.31,.011),(2.79,.33,.008),(4.16,.21,.005)]
        attack=.00064
        phase=f*.76*(a+.00078*(1-np.exp(-a/.005)))
        tick=.08
    elif style=='water':
        partials=[(1,1,.031),(2,.108,.012)]
        attack=.0025
        phase=f*.94*(a-.011*(1-np.exp(-a/.023)))
        tick=.012
    else:
        partials=[(1,1,.032),(3,.102,.024),(5,.043,.017),(7,.022,.009)]
        attack=.0014
        phase=f*.81*a
        tick=.009
    y=np.zeros(len(a))
    for harmonic,gain,decay in partials:
        y+=gain*np.sin(2*np.pi*phase*harmonic)*np.exp(-a/decay)
    y+=tick*rng.normal(0,1,len(a))*np.exp(-a/.003)
    return y*(1-np.exp(-a/attack))
def cue(style,kind):
    sequence={
      'click':[(0,834,.93)],
      'bind': [(0,698,.82),(.037,1046,.8)],
      'on':   [(0,587,.89),(.047,880,1)],
      'off':  [(0,659,.89),(.046,440,1)]
    }[kind]
    t=time({'click':.085,'bind':.154,'on':.176,'off':.173}[kind])
    x=sum(gain*note(style,f,(t-at)*(1.62 if kind=='click' else 1)) for at,f,gain in sequence)
    x*=np.minimum(1,(t[-1]-t)/.015)**2
    goal={'click':.091,'bind':.104,'on':.115,'off':.112}[kind]
    x*=min(.68/max(abs(x)),goal/np.sqrt(np.mean(x*x)))
    return x.astype('<f4')
events={}
demo=[]
for style in ['glass','wood','water','synth']:
    for kind in ['click','bind','on','off']:
        name=style+'_'+kind
        signal=cue(style,kind)
        target=assets/('sounds/ui/'+name+'.ogg')
        subprocess.run([ffmpeg,'-v','error','-y','-f','f32le','-ar',str(rate),'-ac','1','-i','pipe:0',
            '-map_metadata','-1','-c:a','libvorbis','-q:a','6',str(target)],input=signal.tobytes(),check=True)
        events['ui.'+name]={'sounds':[{'name':'slime_catppuccin_bridge:ui/'+name,'preload':True}]}
        decoded=subprocess.run([ffmpeg,'-v','error','-i',str(target),'-f','f32le','pipe:1'],capture_output=True,check=True)
        samples=np.frombuffer(decoded.stdout,dtype='<f4')
        assert 0.065<len(samples)/rate<.19 and np.max(abs(samples))<.85 and .055<np.sqrt(np.mean(samples*samples))<.15
        demo.extend([samples,np.zeros(round((.42 if kind!='off' else .81)*rate)-len(samples))])
(assets/'sounds.json').write_text(json.dumps(events,indent=2)+'\n',encoding='utf8')
with wave.open(str(base.parent/'sound-preview.wav'),'wb') as out:
    out.setparams((1,2,rate,0,'NONE','NONE'))
    out.writeframes((np.concatenate(demo)*32767).astype('<i2').tobytes())
print('Verified',len(events),'short mono Vorbis clips at',rate,'Hz')
from make_wheel import generate
generate(ffmpeg)
