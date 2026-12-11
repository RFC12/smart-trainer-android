import cairocffi as cairo, math, random
W,H=452,678
s=cairo.ImageSurface(cairo.FORMAT_RGB24,W,H); c=cairo.Context(s)
BG=(0.96,0.93,0.87); SKIN=(0.89,0.78,0.66); M=(0.78,0.36,0.25); MD=(0.60,0.24,0.16); T=(0.90,0.82,0.70)
c.set_source_rgb(*BG); c.paint()
def ell(cx,cy,rx,ry,col,rot=0,fib=True,line=True):
    c.save(); c.translate(cx*W,cy*H); c.rotate(rot); c.scale(rx*W,ry*H); c.arc(0,0,1,0,2*math.pi); c.restore()
    g=cairo.RadialGradient(cx*W-rx*W*.3,cy*H-ry*H*.3,1,cx*W,cy*H,max(rx*W,ry*H)*1.1)
    g.add_color_stop_rgb(0,min(1,col[0]+.12),min(1,col[1]+.10),min(1,col[2]+.08)); g.add_color_stop_rgb(1,col[0]*.85,col[1]*.8,col[2]*.8)
    c.set_source(g); c.fill_preserve(); c.set_source_rgba(*MD,0.8); c.set_line_width(1.2); c.stroke()
    if fib:
        c.save(); c.translate(cx*W,cy*H); c.rotate(rot)
        c.set_source_rgba(*MD,0.35); c.set_line_width(0.7)
        for k in range(-6,7):
            x=k/7*rx*W*0.85; hh=ry*H*math.sqrt(max(0,1-(k/7*0.85)**2))*0.9
            c.move_to(x,-hh); c.curve_to(x+3,-hh/3,x-3,hh/3,x,hh); c.stroke()
        c.restore()
def poly(pts,col):
    c.move_to(pts[0][0]*W,pts[0][1]*H)
    for x,y in pts[1:]: c.line_to(x*W,y*H)
    c.close_path(); c.set_source_rgb(*col); c.fill_preserve(); c.set_source_rgba(*MD,0.8); c.set_line_width(1.2); c.stroke()
# base silhouette (tendons/skin)
for side in (-1,1):
    ell(.5+side*.115,.64,.075,.27,T,fib=False)     # legs base
    ell(.5+side*.255,.40,.045,.17,T,rot=side*-0.12,fib=False)  # arms base
    ell(.5+side*.29,.53,.035,.035,SKIN,fib=False)  # hands
    ell(.5+side*.10,.955,.045,.02,SKIN,fib=False)  # feet
ell(.5,.34,.17,.17,T,fib=False)                     # torso base
ell(.5,.075,.06,.06,SKIN,fib=False)                 # head
ell(.5,.135,.035,.03,SKIN,fib=False)                # neck
for side in (-1,1):
    ell(.5+side*.20,.225,.055,.045,M)                     # deltoid
    ell(.5+side*.10,.32,.075,.09,M,rot=side*0.15)         # latissimus
    ell(.5+side*.135,.235,.035,.03,MD)                    # infraspinatus
    ell(.5+side*.22,.31,.035,.06,M,rot=side*-0.1)         # triceps
    ell(.5+side*.27,.43,.032,.075,M,rot=side*-0.15)       # forearm
    ell(.5+side*.07,.50,.065,.055,M)                      # glute
    ell(.5+side*.10,.62,.05,.095,M)                       # hamstrings
    ell(.5+side*.10,.79,.042,.07,M)                       # calves
    ell(.5+side*.10,.885,.018,.04,T,fib=False)            # achilles
ell(.5,.40,.03,.05,MD,fib=False)
poly([(.5,.13),(.63,.19),(.60,.215),(.535,.25),(.5,.35),(.465,.25),(.40,.215),(.37,.19)],M)
c.set_source_rgba(*MD,0.35); c.set_line_width(0.7)
for k in range(-8,9):
    c.move_to(W*.5,H*(.14+abs(k)*.004)); c.line_to(W*(.5+k*.015),H*(.19+abs(k)*.003)); c.stroke()
for side in (-1,1): ell(.5+side*.135,.235,.035,.03,MD)                          # lower back erectors
s.write_to_png('/home/claude/st/art/anatomy_back.png')
