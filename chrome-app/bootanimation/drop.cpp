// "Drop" boot animation renderer. SPDX-License-Identifier: Apache-2.0
// usage: drop OUTDIR FIRST LAST STEP   (writes OUTDIR/NNN.ppm, full screen)
#include <algorithm>
#include <cmath>
#include <cstdio>
#include <cstdlib>
#include <string>
#include <vector>
using F=float; const F PI=3.14159265f;
const int W=1080,H=2392; const F CX=540, CAMY=CAM_Y, MID=1196; // px
const int INTRO=132, LOOP=150, OUT=102; // frames at 60 per second
struct V{F x,y,z;}; V operator+(V a,V b){return{a.x+b.x,a.y+b.y,a.z+b.z};} V operator-(V a,V b){return{a.x-b.x,a.y-b.y,a.z-b.z};} V operator*(V a,F k){return{a.x*k,a.y*k,a.z*k};}
F dot(V a,V b){return a.x*b.x+a.y*b.y+a.z*b.z;} F len(V a){return sqrtf(dot(a,a));} V norm(V a){return a*(1/(len(a)+1e-9f));} V mix(V a,V b,F t){return a*(1-t)+b*t;}
F cl(F x){return std::clamp(x,0.f,1.f);} F ss(F a,F b,F x){x=cl((x-a)/(b-a));return x*x*(3-2*x);} F lerp(F a,F b,F t){return a+(b-a)*t;}
// The metal: an upright ellipsoid, beads, and a flat pill. Units are px, y down, z to the viewer.
struct Blob{V c,r;}; Blob body; V bead[4]; F beadR[4]; int beads; V pillC; F pillW,pillR,fade; V lo,hi;
F smin(F a,F b,F k){F h=std::max(k-std::fabs(a-b),0.f)/k;return std::min(a,b)-h*h*h*k/6;}
F ell(V p,V r){V a{p.x/r.x,p.y/r.y,p.z/r.z},b{p.x/(r.x*r.x),p.y/(r.y*r.y),p.z/(r.z*r.z)};F k=len(a),m=len(b);return m<1e-7f?-std::min({r.x,r.y,r.z}):k*(k-1)/m;}
F map(V p){F d=1e9; if(body.r.x>1)d=ell(p-body.c,body.r); for(int i=0;i<beads;i++)if(beadR[i]>1)d=smin(d,len(p-bead[i])-beadR[i],62); if(pillR>1){V q=p-pillC;q.x-=std::clamp(q.x,-pillW,pillW);d=smin(d,ell(q,{pillR,pillR,pillR*.8f}),50);} return d;}
const F R=118; // the drop at rest
// beads leaving and returning; t runs once round per loop, amp 0 keeps them inside
void satellites(F t,F amp,V c){ const F sz[]={40,31,24}; beads=3; for(int i=0;i<3;i++){F p=t-i*.23f;p-=floorf(p); F o=p<.80f?powf(sinf(PI*p/.80f),1.25f):0; F a=2*PI*(i*.36f+.10f)+2.3f*p; F rho=(i==0?232:i==1?205:178)*o*amp; bead[i]=c+V{cosf(a)*rho,sinf(a)*rho*.92f,sinf(a*1.3f+i)*rho*.28f}; beadR[i]=sz[i];} }
void breathe(F t,F amp){F a=sinf(2*PI*t)*.035f*amp,b=sinf(4*PI*t+1)*.022f*amp;body.r={R*(1+a),R*(1-a+b),R*(1-b)};}
void pose(F f){ body={{CX,MID,0},{0,0,0}};beads=0;pillR=0;fade=1; const F T=f/60;
  if(f<INTRO){ const F rel=.92f, land=1.36f, imp=T-land; // seconds
    if(T<rel){ // wells up and hangs, heavier and heavier
      F u=T/rel,g=1-powf(1-cl(u*1.15f),2.2f); F sag=powf(u,3.2f); F r=lerp(4,R*.86f,g); body={{CX,CAMY+r*.25f+95*g*u+150*sag,0},{r*(1-.10f*sag),r*(1+.22f*sag),r*(1-.10f*sag)}}; beads=2; bead[0]={CX,CAMY,0};beadR[0]=lerp(6,50,ss(0,.35f,u))*(1-.45f*ss(.55f,1,u)); bead[1]={CX,lerp(CAMY,body.c.y-body.r.y*.85f,.55f),0};beadR[1]=lerp(4,36,ss(.1f,.5f,u))*(1-.70f*ss(.6f,1,u)); }
    else if(imp<0){ F u=(T-rel)/(land-rel); F y0=CAMY+R*.86f*.25f+245; F y=lerp(y0,MID,.18f*u+.82f*u*u); F st=.20f+.24f*u; body={{CX,y,0},{R*(1-st*.42f)*lerp(.9f,1,u),R*(1+st)*lerp(.9f,1,u),R*(1-st*.42f)*lerp(.9f,1,u)}}; // the neck snaps back into the hole, a crumb follows the drop
      beads=2; bead[0]={CX,CAMY-10*u,0};beadR[0]=28*(1-ss(0,.5f,u)); bead[1]={CX,lerp(y0-R*1.15f,MID-R*.9f,u*u*u),0};beadR[1]=11*(1-ss(.8f,1,u)); }
    else { F q=.46f*expf(-4.2f*imp)*cosf(17*imp); F y=MID+64*expf(-5*imp)*sinf(13*imp); F A=1-expf(-3*imp); F t=imp*60/LOOP-(INTRO-land*60)/LOOP; breathe(t,A); body.c.y=y; body.r.y*=1-q; body.r.x*=1+q*.52f; body.r.z*=1+q*.52f; satellites(t,A,body.c); }
  } else if(f<INTRO+LOOP){ F t=(f-INTRO)/LOOP; breathe(t,1); satellites(t,1,body.c); }
  else { F t=T-F(INTRO+LOOP)/60; const F go=.50f, in=.80f, spread=1.08f; F A=1-ss(0,.34f,t);
    if(t<go){ breathe(t*60/LOOP,A); satellites(t*60/LOOP,A,body.c); F c=ss(.16f,.42f,t)-ss(.42f,go,t)*1.5f; body.r.y*=1-.34f*c; body.r.x*=1+.20f*c; body.r.z*=1+.20f*c; body.c.y+=58*ss(.16f,.42f,t)-30*ss(.42f,go,t); }
    else { F u=cl((t-go)/(in-go)); F y=lerp(MID+28,CAMY,1-powf(1-u,1.7f)); F k=ss(.72f,1,u); F st=.17f+.36f*sinf(PI*cl(u*1.05f)); F r=R*(1-.62f*k); if(u<1)body={{CX,y,0},{r*(1-st*.42f),r*(1+st*(1-k)),r*(1-st*.42f)}};
      F s=t-in; if(u>.70f){ F w=cl((t-in+.05f)/.30f); F over=1-expf(-9*w*1.0f)*cosf(9*w); F out=ss(spread+.20f,spread+.52f,t); pillC={CX,CAMY,0}; pillR=46*ss(.70f,1,u)*(1-out*.98f); pillW=std::max(0.f,168*over*ss(0,.15f,w))*(1-ss(spread+.10f,spread+.44f,t)); }
      (void)s; fade=1-ss(spread+.42f,spread+.56f,t); } }
  lo={1e9,1e9,0};hi={-1e9,-1e9,0}; auto box=[&](V c,F x,F y){if(x<=1)return;lo.x=std::min(lo.x,c.x-x);lo.y=std::min(lo.y,c.y-y);hi.x=std::max(hi.x,c.x+x);hi.y=std::max(hi.y,c.y+y);}; box(body.c,body.r.x,body.r.y);for(int i=0;i<beads;i++)box(bead[i],beadR[i],beadR[i]);box(pillC,pillR>1?pillW+pillR:0,pillR); lo=lo-V{24,24,0};hi=hi+V{24,24,0}; }
// A photographer's black room: one big soft light overhead, a tall strip to each side, a grey floor.
V env(V d){ F y=-d.y,az=atan2f(d.x,d.z); F c=.005f;
  c+=1.55f*ss(.30f,.52f,y)*(1-.72f*ss(.55f,1,y));                    // overhead light, dimmer at its middle
  c+=.95f*ss(-.16f,-.30f,y)*(1-ss(-.34f,-.80f,y))*.62f;               // floor, lit near the horizon
  F q=std::fabs(az); c+=1.9f*ss(.20f,.12f,std::fabs(az-1.75f))*ss(-.75f,-.45f,y)*ss(.5f,.3f,y); c+=.75f*ss(.13f,.05f,std::fabs(az+1.45f))*ss(-.6f,-.3f,y)*ss(.45f,.25f,y);
  c+=.30f*ss(2.2f,3.0f,q)*ss(-.5f,0,y)*(1-ss(.35f,.6f,y));                              // the far wall draws the outline
  return V{.985f,.995f,1.02f}*c; }
bool hit(V o,V d,F mx,F&t){t=0;for(int i=0;i<84;i++){F s=map(o+d*t);if(s<.06f)return true;t+=s*.92f;if(t>mx)return false;}return false;}
V nrm(V p){const F e=.35f;return norm({map(p+V{e,0,0})-map(p-V{e,0,0}),map(p+V{0,e,0})-map(p-V{0,e,0}),map(p+V{0,0,e})-map(p-V{0,0,e})});}
V shade(F x,F y){ V eye{CX,MID,5200}; V q{x,y,0}; V d=norm(q-eye); V o=q-d*420; F t; if(!hit(o,d,900,t))return{-1,0,0}; V p=o+d*t,n=nrm(p); F c=std::max(0.f,-dot(n,d)); V r=norm(d+n*(2*c)); F k=.88f+.12f*powf(1-c,5); F u; V e; V o2=p+n*1.5f;
  if(hit(o2,r,700,u)){V p2=o2+r*u,n2=nrm(p2);F c2=std::max(0.f,-dot(n2,r));e=env(norm(r+n2*(2*c2)))*.86f;} else e=env(r); return e*k; }
int main(int c,char**v){ int f0=atoi(v[2]),f1=atoi(v[3]),st=atoi(v[4]);
 for(int f=f0;f<=f1;f+=st){ std::vector<V> sum(W*H,V{0,0,0}); auto mid=[&](F g){pose(g);return body.r.x>1?body.c.y:pillC.y;}; F a=mid(f-.25f),b=mid(f+.25f); int n=std::fabs(b-a)>60?1:std::fabs(b-a)>4?7:1; // half-shutter blur when it moves fast
  for(int k=0;k<n;k++){ pose(std::max(0.f,f+(n>1?((k+.5f)/n-.5f)*.5f:0))); if(hi.x<lo.x)continue; int x0=std::max(1,int(lo.x)),x1=std::min(W-2,int(hi.x)),y0=std::max(1,int(lo.y)),y1=std::min(H-2,int(hi.y)); int w=x1-x0+1,h=y1-y0+1; if(w<3||h<3)continue; std::vector<V> im(w*h);
   auto tone=[](V q){auto g=[](F l){return 1-expf(-1.7f*std::max(0.f,l));};return q.x<0?V{0,0,0}:V{g(q.x),g(q.y),g(q.z)};};
   for(int y=0;y<h;y++)for(int x=0;x<w;x++)im[y*w+x]=tone(shade(x0+x+.5f,y0+y+.5f));
   std::vector<char> e(w*h); for(int y=1;y<h-1;y++)for(int x=1;x<w-1;x++){F q=im[y*w+x].y;for(int o:{1,-1,w,-w,w+1,-w-1})if(std::fabs(q-im[y*w+x+o].y)>.045f)e[y*w+x]=1;}
   int A=n>1?2:4; for(int y=0;y<h;y++)for(int x=0;x<w;x++){V q=im[y*w+x];if(e[y*w+x]){V s{0,0,0};for(int j=0;j<A;j++)for(int i=0;i<A;i++)s=s+tone(shade(x0+x+(i+.5f)/A,y0+y+(j+.5f)/A));q=s*(1.f/(A*A));}V&z=sum[(y0+y)*W+x0+x];z=z+q*(fade/n);} }
  std::vector<unsigned char> px(W*H*3); unsigned rs=f*7919+1; for(int i=0;i<W*H;i++){F ch[]={sum[i].x,sum[i].y,sum[i].z};for(int j=0;j<3;j++){F g=powf(cl(ch[j]),1/2.2f)*255;rs=rs*1664525u+1013904223u;px[i*3+j]=ch[j]<=0?0:(unsigned char)std::min(255.f,g+(rs>>24)/256.f);}}
  char nm[16];snprintf(nm,16,"/%03d.ppm",f);FILE*o=fopen((std::string(v[1])+nm).c_str(),"wb");fprintf(o,"P6\n%d %d\n255\n",W,H);fwrite(px.data(),1,px.size(),o);fclose(o);} }
