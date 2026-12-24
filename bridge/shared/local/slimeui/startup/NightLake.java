package local.slimeui.startup;

import java.util.Arrays;
import java.util.Random;
import static java.lang.Math.*;

/** A tiny pixel landscape rendered into the startup texture. Coordinates are
 * relative to a 540-line canvas. No game textures or text are used here. */
public final class NightLake {
    public static final int H=540;
    private static final int WATER=399;
    private static final double TAU=2*PI;
    public final int w;
    private final int[] sky,frame,shore;
    private final float[] noise=new float[256*256];
    private final int[] wake=new int[H],wind=new int[H];
    private final int[] grad=new int[256];
    private final int ink,dark,dim,mid,light,frost,haze,accent,other,halo;
    private final Random rand=new Random(0x73A5B09DL);
    private final int mx,my=104,cx,cy;
    private final Star[] stars;
    private record Star(int x,int y,int c,double speed,double seed,int size){}
    private static double sat(double d){return max(0,min(1,d));}
    private static double smooth(double x){x=sat(x);return x*x*(3-2*x);}
    private static int rgb(int r,int g,int b){return (r<<16)|(g<<8)|b;}
    private static int mix(int a,int b,double f){
        int n=(int)(sat(f)*256),m=256-n;
        return (((a&0xff00ff)*m+(b&0xff00ff)*n)>>>8&0xff00ff)
              |(((a&0x00ff00)*m+(b&0x00ff00)*n)>>>8&0x00ff00);
    }
    private static int add(int base,int glow,double alpha){
        if(alpha<.003)return base;
        int a=(int)(alpha*256);
        int r=(base>>16)+(((glow>>16)*a)>>8);
        int g=((base>>8)&255)+((((glow>>8)&255)*a)>>8);
        int b=(base&255)+(((glow&255)*a)>>8);
        return rgb(min(255,r),min(255,g),min(255,b));
    }
    private static int hsv(double h,double s,double v){
        return java.awt.Color.HSBtoRGB((float)(h-floor(h)),(float)s,(float)v)&0xffffff;
    }
    public NightLake(int width,int color){
        w=width;mx=(int)(w*.777);cx=(int)(w*.817);cy=WATER-12;
        sky=new int[w*WATER];frame=new int[w*H];shore=new int[w*H];
        for(int i=0;i<noise.length;i++)noise[i]=rand.nextFloat()-.5f;
        var hsv=java.awt.Color.RGBtoHSB((color>>16)&255,(color>>8)&255,color&255,null);
        double h=hsv[0],s=sat(hsv[1]*4);
        // Keep the selected hue on bright details. Cooler shadows create depth.
        double cool=Math.clamp(1.65*sin(TAU*(.64-h)),-1,1);
        double h2=h+.091*cool;
        ink=mix(0x060913,hsv(h2,.58,.075),.59*s);
        dark=mix(0x0e1222,hsv(h2,.66,.165),.80*s);
        dim=mix(0x262941,hsv(h2,.52,.33),.80*s);
        mid=mix(0x535876,hsv(h+.025*cool,.48,.635),.79*s);
        light=mix(0x9c9ebc,hsv(h,.38,.925),.88*s);
        accent=mix(color,hsv(h,hsv[1]*.72,1),sat(.74-hsv[2])*.90);
        other=mix(0x899dc9,hsv(h+.157*cool,.57,.99),.85*s);
        frost=mix(accent,0xf6fbff,.76);
        haze=mix(light,hsv(h-.098*cool,.35,.99),.50*s);
        halo=mix(haze,0xffdcae,.31);
        for(int i=0;i<256;i++){
            double v=i/255.;
            grad[i]=v<.37?mix(ink,dark,v/.37):v<.7?mix(dark,dim,(v-.37)/.33):
                v<.88?mix(dim,mid,(v-.70)/.18):mix(mid,haze,(v-.88)/.12);
        }
        paintSky();
        stars=new Star[max(95,(int)(w*.50))];
        for(int i=0;i<stars.length;i++){
            int x=rand.nextInt(w),y=(int)(pow(rand.nextDouble(),1.24)*.644*H);
            stars[i]=new Star(x,y,rand.nextBoolean()?frost:other,.85+rand.nextDouble()*2,
                rand.nextDouble()*TAU,i%29==0?3:i%9==0?2:1);
        }
        range(0);range(1);range(2);range(3);
        // Keep the middle quiet, especially on narrow windows.
        for(int y=225;y<366;y++)for(int x=0;x<w;x++){
            double dx=Math.abs(x-w*.5)/Math.min(w*.375,270.);
            double v=smooth((366.-y)/44.)*smooth((y-225.)/59.);
            int i=y*w+x;
            sky[i]=mix(sky[i],dark,.41*v*smooth((1.1-dx)*2.7));
        }
        forests();
        for(int y=WATER;y<H;y++){wake[y]=rand.nextInt(511);wind[y]=rand.nextInt(371);}
    }
    private double n(double x,double y){
        int ix=(int)floor(x),iy=(int)floor(y);
        double u=smooth(x-ix),v=smooth(y-iy);
        int a=ix&255,b=(ix+1)&255,c=(iy&255)<<8,d=((iy+1)&255)<<8;
        return (noise[c+a]*(1-u)+noise[c+b]*u)*(1-v)+(noise[d+a]*(1-u)+noise[d+b]*u)*v;
    }
    private double fb(double x,double y){
        return n(x,y)+.56*n(2.07*x+9,2.07*y+2)+.27*n(4.1*x+13,4.1*y+52)
                +.15*n(8.44*x,8.44*y+9)+.086*n(18*x+6,18*y);
    }
    private void paintSky(){
        // A high sky with a faint cloudy band and warmer light at the horizon.
        for(int y=0;y<WATER;y++)for(int x=0;x<w;x++){
            double u=x/(double)w,v=y/(double)WATER;
            double d=v-.14-.32*u,gas=fb(x*.009,y*.017);
            double dust=sat(.83-abs(d+gas*.16)*3.6);
            double side=abs(u-.5)*2;
            double ridge=.053*gas+.013*rand.nextDouble();
            double weight=sat(v+ridge+.025*dust-.028+side*.02);
            int c=grad[(int)(255*weight)];
            c=add(c,other,(gas+.39)*dust*dust*.16);
            c=add(c,halo,.355*pow(v,7)*(.82+.17*cos(10*u)));
            double dx=x-mx,dy=y-my,r2=dx*dx+dy*dy;
            c=add(c,accent,.29/(1+r2*.00044)+.081/(1+r2*.000025));
            sky[y*w+x]=c;
        }
    }
    private void range(int layer){
        int[] ridge=new int[w];
        for(int x=0;x<w;x++){
            double u=x/(double)w,side=pow(abs(2*u-1),1.37);
            double profile=layer==0?348-112*side:layer==1?368-117*side:layer==2?380-83*side:389-53*side;
            if(layer==1){
                profile-=max(0,81-abs(x-w*.116)*.84);
                profile-=max(0,71-abs(x-w*.872)*.77);
                profile-=max(0,33-abs(x-w*.226)*.58);
            }
            double crag=fb(x*.0082+48*layer,113+8*layer)+.08*fb(x*.089,30+layer);
            ridge[x]=(int)(profile+crag*(layer<2?56:31)+rand.nextDouble()*1.7);
        }
        for(int x=0;x<w;x++){
            int top=max(0,ridge[x]);
            if(top>=WATER)continue;
            for(int y=top;y<WATER;y++){
                int dist=y-top;
                double u=x/(double)w;
                double fog=smooth((y-258.)/149.);
                int c=switch(layer){
                    case 0 -> mix(mid,haze,fog*.89);
                    case 1 -> mix(mix(dim,mid,.17),light,fog*.55);
                    case 2 -> mix(dark,mid,fog*.66);
                    default -> mix(ink,mid,fog*.38);
                };
                if(layer<=1){
                    // Sloping rock faces, striations and snow on windward ridges.
                    int sx=(int)max(0,min(w-1,x+(u>.5?1:-1)*dist*.535));
                    int a=ridge[max(0,sx-8)],b=ridge[min(w-1,sx+8)];
                    double slope=(b-a)*(u>.5?-1:1)/19.;
                    double detail=n(sx*.084,y*.042)+.44*n(sx*.24,y*.155);
                    double face=slope+detail*1.15;
                    c=mix(c,face>.13?light:dark,face>.13?.17+.13*sat(face):.17);
                    double snow=sat((324-top)/100.)*(1-.19*layer);
                    if(face>.03 && dist<(7+34*face+23*detail)*snow)
                        c=mix(c,face>.51?frost:haze,(layer==0?.31:.65)*snow);
                }
                sky[y*w+x]=c;
            }
        }
    }
    private void pixel(int[] target,int x,int y,int c){
        if(x>=0&&x<w&&y>=0&&y<target.length/w)target[y*w+x]=c;
    }
    private void line(int[] target,int x1,int y,int x2,int c){
        if(y<0||y>=target.length/w)return;
        int l=max(0,x1),r=min(w-1,x2);
        if(r>=l)Arrays.fill(target,y*w+l,y*w+r+1,c);
    }
    private void fir(int[] target,int x,int y,int tall,int c,int edge){
        int crown=y-tall,lean=rand.nextInt(3)-1;
        for(int j=0;j<=tall;j++){
            int cy=crown+j,tx=x+(tall-j)*lean/65;
            int trunk=max(0,(int)(j*.014));
            line(target,tx-trunk,cy,tx+trunk,c);
        }
        double branch=rand.nextDouble()*.045+.112;
        int levels=5+tall/19;
        for(int l=0;l<levels;l++){
            double p=(l+1.)/levels;
            int reach=max(1,(int)(tall*branch*(.17+.83*p)));
            int at=crown+(int)(p*tall*.73);
            for(int dir=-1;dir<=1;dir+=2){
                int len=max(1,(int)(reach*(.65+.55*rand.nextDouble())));
                int base=at-(int)(len*.63)+rand.nextInt(max(1,len/4));
                int shake=0;
                for(int dx=0;dx<=len;dx++){
                    double q=(double)dx/len;
                    int px=x+dx*dir+(y-base)*lean/65;
                    if(dx%3==0)shake=rand.nextInt(3)-1;
                    int cy=base+(int)(sqrt(q)*len*.89)+shake;
                    int dy=max(0,(int)((1-q)*len*.79)+rand.nextInt(max(2,len/6))-1);
                    for(int k=0;k<=dy;k++)pixel(target,px,cy+k,k==0&&dir==(x>w/2?-1:1)&&dx%4!=0?edge:c);
                    if(dx%3==1)pixel(target,px,cy+dy+1,c);
                }
            }
        }
    }
    private void forests(){
        for(int l=0;l<3;l++){
            int base=l==0?mix(dim,mid,.35):l==1?mix(dark,dim,.42):mix(ink,dark,.65);
            for(int x=0;x<w;x++){
                double side=abs(2.*x/w-1.);
                int y=(int)(386+l*6-pow(side,1.52)*(48-13*l)+fb(.012*x,13+l)*13);
                for(int j=max(0,y);j<WATER;j++)sky[j*w+x]=mix(base,mid,(j-y)*.0028);
                if(rand.nextDouble()<.48){
                    int h=2+(int)((3+side*(12+l*8))*rand.nextDouble());
                    fir(sky,x,y+1,h,base,mix(base,light,.097));
                }
            }
        }
        // Low island under a single lit cabin.
        for(int x=cx-89;x<cx+119;x++){
            int y=(int)(cy+abs(cx-x)*.127+2*n(x*.05,215));
            for(int a=y;a<WATER;a++)pixel(sky,x,a,ink);
            if(abs(x-cx)>24&&rand.nextInt(6)==0)fir(sky,x,y+2,rand.nextInt(18)+8,ink,dark);
        }
        for(int y=cy-12;y<=cy+1;y++)line(sky,cx-14,y,cx+14,0x17152a);
        for(int dy=0;dy<=11;dy++){
            int x1=cx-8-dy,x2=cx+7+dy;
            line(sky,x1,cy-22+dy,x2,dy==0?light:dark);
            line(sky,x1,cy-22+dy,x1+2,mix(light,mid,.38));
            line(sky,x1+3,cy-22+dy,x1+dy*2,ink);
        }
        for(int j=cy-26;j<cy-16;j++)line(sky,cx+6,j,cx+8,ink);
        for(int j=cy-8;j<cy-3;j++)for(int tx:new int[]{-10,-6,2,6,10})
            line(sky,cx+tx,j,cx+tx+1,0xffcd84);
        for(int x=0;x<w;x++){
            double side=abs(2.*x/w-1.);
            if(side<.48)continue;
            int edge=(int)(H+25-(side-.48)*226+fb(.021*x,77)*19);
            for(int y=max(0,edge);y<H;y++)shore[y*w+x]=ink;
        }
        for(int side=0;side<2;side++){
            for(int i=0;i<53;i++){
                int dx=(int)(rand.nextDouble()*w*.209);
                int x=side==0?dx:w-1-dx;
                int y=(int)(H-5+rand.nextDouble()*36);
                int h=(int)((1-dx/(.23*w))*(85+rand.nextDouble()*121));
                fir(shore,x,y,h,ink,mix(ink,mid,.17));
            }
            int x=side==0?(int)(.051*w):(int)(.955*w);
            fir(shore,x,H+19,side==0?279:241,ink,mix(ink,light,.14));
        }
    }


    // Two curtains of light with independently drifting folds and fine vertical rays.
    private void aurora(double t){
        for(int k=0;k<2;k++)for(int x=0;x<w;x++){
            double u=x/(double)w;
            double phase=t*(k==0?.38:-.29)+k*3.9;
            double fold=sin(6.83*u+phase+.65*sin(14*u-phase));
            double drift=sin(16.5*u+.66*phase+k)+.43*sin(35*u-1.3*phase);
            int rim=(int)((k==0?112:64)+44*fold+22*drift+7*n(27*u,t*.25+k));
            double beam=.7+.33*n(x*.045+t*.6,k)+.23*n(x*.23+t*.7,k)+.095*n(x*.85+t,k);
            double opacity=(k==0?.85:.46)*beam*(.8+.2*sin(13*u-k+phase));
            int color=mix(other,accent,k==0?.61+.32*sin(8*u+phase):.17);
            int edge=mix(color,haze,.43);
            for(int y=0;y<min(rim+38,208);y++){
                int i=y*w+x;
                double a=rim-y;
                double shade=sat((206-y)*.022);
                double body=sat(1-(a>=0?a*.0069:-a*.029));
                double arc=1/(1+a*a*.009);
                frame[i]=add(frame[i],a<0?edge:color,opacity*shade*(.53*body*body+.22*arc));
            }
        }
    }
    private void spark(int x,int y,int r,int c,double light){
        if(x<r||x>=w-r||y<r||y>=H-r)return;
        int i=y*w+x;
        frame[i]=add(frame[i],c,light);
        for(int v=1;v<=r;v++){
            double q=light*(r+1-v)/(r+1);
            frame[i+v*w]=add(frame[i+v*w],c,.74*q);
            frame[i-v*w]=add(frame[i-v*w],c,.74*q);
            if(v<r){
                frame[i+v]=add(frame[i+v],c,.62*q);
                frame[i-v]=add(frame[i-v],c,.62*q);
            }
        }
    }
    private void heavens(double t){
        aurora(t);
        for(Star s:stars){
            if(s.y>190 && s.x>w*.22 && s.x<w*.78)continue;
            if(s.y>206 && abs(s.x*2.-w)>.65*w)continue;
            double bright=.64+.36*sin(t*s.speed+s.seed);
            spark(s.x,s.y,s.size==1?0:s.size,s.c,(s.size==1?.58:1.13)*bright*sat((250.-s.y)/60));
        }
        // A cut-out crescent letting the aurora show through its dark side.
        for(int y=-31;y<=31;y++)for(int x=-31;x<=31;x++){
            int i=(y+my)*w+x+mx;
            if(x*x+y*y<=29*29&&(x-12)*(x-12)+(y+10)*(y+10)>27*27)
                frame[i]=mix(frost,0xffffff,.33-y*.010);
        }
        for(int k=0;k<2;k++){
            double r=(t+k*2.06+.244)%3.34;
            if(r>1.22)continue;
            double q=r/1.22;
            double alpha=smooth(q*6)*smooth((1-q)*2.8);
            int x0=(int)(w*((k==0?.53:.94)-.38*q)),y0=(int)((k==0?9:22)+137*q);
            for(int j=0;j<105;j++){
                int x=x0+j,y=y0-(int)(j*137/(w*.38));
                if(x>=w||y<2||x<0)continue;
                int i=y*w+x;
                double b=1-j/105.,a=b*b*alpha;
                frame[i]=add(frame[i],frost,a*.99);
                frame[i+w]=add(frame[i+w],accent,a*.48);
                frame[i-w]=add(frame[i-w],other,a*.28);
                frame[i+2*w]=add(frame[i+2*w],accent,a*.12);
            }
            spark(x0,y0,3,0xffffff,1.17*alpha);
        }
        double pulse=.73+.13*sin(t*2.6)+.06*sin(t*6.39);
        for(int y=-23;y<16;y++)for(int x=-33;x<=33;x++){
            int i=(cy-6+y)*w+cx+x;
            double a=sat(1-x*x/1089.-y*y/367.);
            frame[i]=add(frame[i],0xff9743,.31*pulse*a*a);
        }
        for(int j=0;j<7;j++){
            double a=(t*.34+j/7.)%1;
            int x=cx+7+(int)(a*19+sin(8*a-t*2)*2),y=cy-26-(int)(a*32);
            int r=1+(int)(a*4);
            for(int l=-r;l<=r;l++)for(int h=-r;h<=r;h++){
                if(l*l+h*h>r*r)continue;
                int i=(y+l)*w+x+h;
                frame[i]=add(frame[i],light,.21*(1-a));
            }
        }
    }
    private void lake(double t){
        for(int y=WATER;y<H;y++){
            int dy=y-WATER;
            double depth=dy/(double)(H-WATER);
            double speed=t*1.9+wind[y];
            int sy=WATER-1-(int)abs(dy*1.88+(sin(speed)*7+sin(wake[y]+t*2.2)*8)*depth);
            int wave=(int)(sin(speed)*depth*21+sin(wake[y]-t*1.6)*depth*13);
            double row=sin(wake[y]+t*.77);
            double glitter=sat(row*.58+.57);
            int base=mix(dim,ink,depth*.91+.05);
            double shift=sin(speed*.88)*12;
            int dist=max(1,(int)(6+depth*29));
            double gain=.44+.09*row+.09*sin(speed);
            int offset=0,level=0;
            for(int x=0;x<w;x++){
                if((x+wake[y])%dist==0||x==0){
                    int index=wind[y]*131+x*39;
                    double wobble=sin(t*1.85+noise[index&65535]*9);
                    offset=wave+(int)(wobble*(2+depth*8));
                    level=max(0,min(WATER-1,sy+(int)(wobble*(1+depth*12))))*w;
                }
                int source=level+max(0,min(w-1,x+offset));
                int c=mix(base,frame[source],gain);
                double cabin=abs(x-cx+shift*(.5+depth));
                if(cabin<48)c=add(c,0xffb562,sat(1-cabin/(9+depth*49))*glitter*.52*sat(1-1.24*depth));
                double reflection=abs(x-mx+offset*1.3);
                if(reflection<80)c=add(c,accent,sat(1-reflection/(30+depth*48))*glitter*
                    (.11+depth*.4)*(.46+.54*glitter));
                frame[y*w+x]=c;
            }
        }
        for(int i=w*264;i<frame.length;i++)if(shore[i]!=0)frame[i]=shore[i];
        for(int j=0;j<37;j++){
            double px=(j*731%97)/97.;
            int x=(int)(w*px+4*sin(t*.88+j));
            int y=397+j*347%127+(int)(6*sin(t*.67+2*j));
            if(abs(x-.5*w)<.214*w&&abs(y-464)<24)continue;
            spark(x,y,j%4==0?2:0,j%3==0?halo:accent,.88*pow(.5+.5*sin(t*1.7+j*3.797),2));
        }
    }
    private void meter(double t,double p,double a){
        if(a<=.001)return;
        int half=min((int)(.29*w),max(119,min(192,(int)(w*.18))));
        int start=w/2-half,end=w/2+half,y=464;
        int tip=start+(int)round(2*half*sat(p));
        int shine=(int)((t*.43%1)*(end-start+100))-50+start;
        int edge=mix(accent,frost,.25);
        for(int x=start-24;x<=end+24;x++){
            int r=max(0,max(start-x,x-end));
            int dx=x-tip;
            double scan=sat(1-abs(shine-x)*.027);
            int fill=mix(accent,frost,sat((x-start)*.41/(2*half)+.41*scan));
            for(int dy=-21;dy<=21;dy++){
                int i=(y+dy)*w+x;
                int d=dy*dy+r*r;
                int c=mix(frame[i],ink,.72*sat(1-d/441.));
                if(x<tip)c=add(c,accent,.23/(1+.071*d));
                if(d<=15)c=mix(c,edge,.42);
                if(d<=8)c=dark;
                if(d<=3&&x<=tip&&p>0)c=fill;
                if(abs(dx)<21){
                    c=add(c,accent,.65/(1+.06*(dx*dx+dy*dy)));
                    if(abs(dx)+abs(dy)<=4)c=frost;
                    if(abs(dx)+abs(dy)<=2)c=0xffffff;
                }
                frame[i]=mix(frame[i],c,a);
            }
        }
    }
    /** Returned pixel array is valid until the next render. */
    public int[] render(double seconds,double progress,double barAlpha){
        System.arraycopy(sky,0,frame,0,sky.length);
        heavens(seconds);
        lake(seconds);
        meter(seconds,progress,barAlpha);
        return frame;
    }
}
