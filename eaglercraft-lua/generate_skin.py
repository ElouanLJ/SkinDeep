#!/usr/bin/env python3
import base64, json, sys
from pathlib import Path
from PIL import Image

root = Path(__file__).resolve().parent
raw = base64.b64decode((root / "skin.png.b64").read_text().strip())
(root / "skin.png").write_bytes(raw)
im = Image.open(root / "skin.png").convert("RGBA")
if im.size != (64, 64):
    raise SystemExit(f"Skin must be 64x64, got {im.size}")

# Face UV rectangles follow the 64x64 Minecraft Alex (3-pixel arm) layout.
# Alex arms occupy the three pixels directly adjacent to the torso.
parts = [
 ("head", -4,24,-4,8,8,8, {"top":(8,0),"bottom":(16,0),"right":(0,8),"front":(8,8),"left":(16,8),"back":(24,8)}),
 ("torso", -4,12,-2,8,12,4, {"top":(20,16),"bottom":(28,16),"right":(16,20),"front":(20,20),"left":(28,20),"back":(32,20)}),
 ("right_arm", -7,12,-2,3,12,4, {"top":(44,16),"bottom":(47,16),"right":(40,20),"front":(44,20),"left":(47,20),"back":(50,20)}),
 ("left_arm", 4,12,-2,3,12,4, {"top":(36,48),"bottom":(39,48),"right":(32,52),"front":(36,52),"left":(39,52),"back":(42,52)}),
 ("right_leg", -4,0,-2,4,12,4, {"top":(4,16),"bottom":(8,16),"right":(0,20),"front":(4,20),"left":(8,20),"back":(12,20)}),
 ("left_leg", 0,0,-2,4,12,4, {"top":(20,48),"bottom":(24,48),"right":(16,52),"front":(20,52),"left":(24,52),"back":(28,52)}),
 ("hat", -4,24,-4,8,8,8, {"top":(40,0),"bottom":(48,0),"right":(32,8),"front":(40,8),"left":(48,8),"back":(56,8)}),
 ("jacket", -4,12,-2,8,12,4, {"top":(20,32),"bottom":(28,32),"right":(16,36),"front":(20,36),"left":(28,36),"back":(32,36)}),
 ("right_sleeve", -7,12,-2,3,12,4, {"top":(44,32),"bottom":(47,32),"right":(40,36),"front":(44,36),"left":(47,36),"back":(50,36)}),
 ("left_sleeve", 4,12,-2,3,12,4, {"top":(52,48),"bottom":(55,48),"right":(48,52),"front":(52,52),"left":(55,52),"back":(58,52)}),
 ("right_pants", -4,0,-2,4,12,4, {"top":(4,32),"bottom":(8,32),"right":(0,36),"front":(4,36),"left":(8,36),"back":(12,36)}),
 ("left_pants", 0,0,-2,4,12,4, {"top":(4,48),"bottom":(8,48),"right":(0,52),"front":(4,52),"left":(8,52),"back":(12,52)}),
]
vox = {}
def add(x,y,z, rgba, layer, part, face):
    r,g,b,a = rgba
    if a == 0: return
    key = (round(x,3), round(y,3), round(z,3), layer, part, face)
    if key not in vox:
        vox[key] = (x*0.90/16.0, y*0.90/16.0, z*0.90/16.0, (r<<16)|(g<<8)|b, a/255.0, layer, part, face)

for name,x0,y0,z0,w,h,d,uv in parts:
    layer = name in ("hat","jacket","right_sleeve","left_sleeve","right_pants","left_pants")
    for face,(u0,v0) in uv.items():
        if face in ("front","back"): fw,fh = w,h
        elif face in ("left","right"): fw,fh = d,h
        else: fw,fh = w,d
        for vv in range(fh):
            for uu in range(fw):
                rgba = im.getpixel((u0+uu,v0+vv))
                if rgba[3] == 0: continue
                # Each texel is placed at the center of its actual model-space face pixel.
                # This matches BodyFrame's per-quad UV interpolation in the Fabric renderer.
                # Match the U/V directions of Fabric's per-quad UV interpolation.
                if face == "front": x,y,z = x0+w-uu-0.5, y0+h-vv-0.5, z0+d
                elif face == "back": x,y,z = x0+uu+0.5, y0+h-vv-0.5, z0
                elif face == "right": x,y,z = x0+w, y0+h-vv-0.5, z0+uu+0.5
                elif face == "left": x,y,z = x0, y0+h-vv-0.5, z0+d-uu-0.5
                elif face == "top": x,y,z = x0+w-uu-0.5, y0+h, z0+vv+0.5
                else: x,y,z = x0+w-uu-0.5, y0, z0+d-vv-0.5
                if layer:
                    # Minecraft outer skin layers use a 0.25-pixel inflation.
                    if face == "front": z += 0.25
                    elif face == "back": z -= 0.25
                    elif face == "right": x += 0.25
                    elif face == "left": x -= 0.25
                    elif face == "top": y += 0.25
                    else: y -= 0.25
                add(x, y, z, rgba, 1 if layer else 0, name, face)

rows = list(vox.values())
out = ["local SKIN_VOXELS = {"]
for x,y,z,color,alpha,layer,part,face in rows:
    out.append(f"  {{{x:.5f},{y:.5f},{z:.5f},0x{color:06X},{alpha:.3f},{layer},\"{part}\",\"{face}\"}},")
out.append("}")
template = (root / "main.lua").read_text()
if "--__SKIN_VOXELS__" not in template:
    raise SystemExit("Missing --__SKIN_VOXELS__ insertion marker in main.lua")
(root / "main.lua").write_text(template.replace("--__SKIN_VOXELS__", "\n".join(out)))
print(f"Generated {len(rows)} skin voxels from {sum(1 for p in im.getdata() if p[3])} opaque PNG pixels.")
