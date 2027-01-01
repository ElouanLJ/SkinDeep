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

# Face UV rectangles follow the classic 64x64 Minecraft skin layout.
# Each part: name, model origin in pixels, dimensions, UV rectangles.
parts = [
 ("head", -4,24,-4,8,8,8, {"top":(8,0),"bottom":(16,0),"right":(0,8),"front":(8,8),"left":(16,8),"back":(24,8)}),
 ("torso", -4,12,-2,8,12,4, {"top":(20,16),"bottom":(28,16),"right":(16,20),"front":(20,20),"left":(28,20),"back":(32,20)}),
 ("right_arm", -8,12,-2,4,12,4, {"top":(44,16),"bottom":(48,16),"right":(40,20),"front":(44,20),"left":(48,20),"back":(52,20)}),
 ("left_arm", 4,12,-2,4,12,4, {"top":(36,48),"bottom":(40,48),"right":(32,52),"front":(36,52),"left":(40,52),"back":(44,52)}),
 ("right_leg", -4,0,-2,4,12,4, {"top":(4,16),"bottom":(8,16),"right":(0,20),"front":(4,20),"left":(8,20),"back":(12,20)}),
 ("left_leg", 0,0,-2,4,12,4, {"top":(20,48),"bottom":(24,48),"right":(16,52),"front":(20,52),"left":(24,52),"back":(28,52)}),
 ("hat", -4,24,-4,8,8,8, {"top":(40,0),"bottom":(48,0),"right":(32,8),"front":(40,8),"left":(48,8),"back":(56,8)}),
 ("jacket", -4,12,-2,8,12,4, {"top":(20,32),"bottom":(28,32),"right":(16,36),"front":(20,36),"left":(28,36),"back":(32,36)}),
 ("right_sleeve", -8,12,-2,4,12,4, {"top":(44,32),"bottom":(48,32),"right":(40,36),"front":(44,36),"left":(48,36),"back":(52,36)}),
 ("left_sleeve", 4,12,-2,4,12,4, {"top":(52,48),"bottom":(56,48),"right":(48,52),"front":(52,52),"left":(56,52),"back":(60,52)}),
 ("right_pants", -4,0,-2,4,12,4, {"top":(4,32),"bottom":(8,32),"right":(0,36),"front":(4,36),"left":(8,36),"back":(12,36)}),
 ("left_pants", 0,0,-2,4,12,4, {"top":(20,48),"bottom":(24,48),"right":(16,52),"front":(20,52),"left":(24,52),"back":(28,52)}),
]
# The outer layer is offset half a pixel from the base cuboid.
vox = {}
def add(x,y,z, rgba, layer):
    r,g,b,a = rgba
    if a == 0: return
    key = (round(x,3), round(y,3), round(z,3), layer)
    if key not in vox:
        vox[key] = (x/16.0, y/16.0, z/16.0, (r<<16)|(g<<8)|b, a/255.0, layer)

for name,x0,y0,z0,w,h,d,uv in parts:
    layer = name in ("hat","jacket","right_sleeve","left_sleeve","right_pants","left_pants")
    # Outer UV maps use the matching base part dimensions.
    for face,(u0,v0) in uv.items():
        if face in ("front","back"): fw,fh = w,h
        elif face in ("left","right"): fw,fh = d,h
        else: fw,fh = w,d
        for vv in range(fh):
            for uu in range(fw):
                sx,sy = u0+uu,v0+vv
                rgba = im.getpixel((sx,sy))
                if rgba[3] == 0: continue
                if face == "front": x,y,z = x0+uu, y0+h-1-vv, z0+d-1
                elif face == "back": x,y,z = x0+w-1-uu, y0+h-1-vv, z0
                elif face == "right": x,y,z = x0+w-1, y0+h-1-vv, z0+d-1-uu
                elif face == "left": x,y,z = x0, y0+h-1-vv, z0+uu
                elif face == "top": x,y,z = x0+uu, y0+h-1, z0+d-1-vv
                else: x,y,z = x0+uu, y0, z0+vv
                # Slightly expand the outer layer so it does not z-fight with the base.
                if layer:
                    cx,cy,cz = x0+(w-1)/2, y0+(h-1)/2, z0+(d-1)/2
                    if face == "front": z += 0.5
                    elif face == "back": z -= 0.5
                    elif face == "right": x += 0.5
                    elif face == "left": x -= 0.5
                    elif face == "top": y += 0.5
                    else: y -= 0.5
                add(x-cx if layer else x, y-cy if layer else y, z-cz if layer else z, rgba, 1 if layer else 0)

# Merge duplicate voxel centers from intersecting faces; retain the first opaque face.
rows = list(vox.values())
out = ["local SKIN_VOXELS = {"]
for x,y,z,color,alpha,layer in rows:
    out.append(f"  {{{x:.5f},{y:.5f},{z:.5f},0x{color:06X},{alpha:.3f},{layer}}},")
out.append("}")
snippet = "\n".join(out)
template = (root / "main.lua").read_text()
if "--__SKIN_VOXELS__" not in template:
    raise SystemExit("Missing --__SKIN_VOXELS__ insertion marker in main.lua")
(root / "main.lua").write_text(template.replace("--__SKIN_VOXELS__", snippet))
print(f"Generated {len(rows)} skin voxels from {sum(1 for p in im.getdata() if p[3])} opaque PNG pixels.")
