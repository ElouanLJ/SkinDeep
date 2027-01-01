local active = false
local phase = "HUMAN"
local phaseTime = 0
local clock = 0
local voxels = {}
local nodes = {}
local cubeMeshes = {}
local lastX, lastY, lastZ = nil, nil, nil
local velX, velY, velZ = 0, 0, 0
local bodyYaw = 0
local bodySin, bodyCos = 0, 1
local gaitPhase = 0
local transferAiming = false
local transfer = nil
local transferPreviewNodes = {}
local transferPreviewStride = 1
local climbEnabled = false
local climbNoticeCooldown = 0
local disguiseTargets = {}
local disguiseCell = nil
local disguiseWater = false
local disguiseActive = false
local disguiseProxy = nil
local disguiseCapturePending = false
local disguiseCaptureSource = nil
local BODY_SCALE = 0.90

-- Replace chat spam with one temporary action-bar style status message.
local statusText = nil
local statusUntil = 0

local function showStatus(message, duration)
  statusText = tostring(message)
  statusUntil = timer.time() + (duration or 2.6)
end

hud.add("skindeep_actionbar", function(ctx)
  if not statusText or timer.time() > statusUntil or not game.inWorld() then
    return
  end
  local width = ctx:textWidth(statusText) + 16
  local height = ctx:fontHeight() + 8
  local x = (ctx.width - width) / 2
  local y = ctx.height - 62
  ctx:rect(x, y, width, height, "#B0101020")
  ctx:outline(x, y, width, height, "#B08B7CFF")
  ctx:centeredText(statusText, ctx.width / 2, y + 4, "white")
end)

--__SKIN_VOXELS__

local function clamp(v, lo, hi)
  return math.max(lo, math.min(hi, v))
end

local function smooth(v)
  v = clamp(v, 0, 1)
  return v * v * (3 - 2 * v)
end

-- Same deterministic per-voxel hash used by the original Swarm class.
local function swarmHash(k, salt)
  local h = (k * -1640531535 + salt * -2048144777) & 0xffffffff
  h = (h ~ (h >> 15)) & 0xffffffff
  h = (h * 739982445) & 0xffffffff
  h = (h ~ (h >> 12)) & 0xffffffff
  h = (h * 695872825) & 0xffffffff
  h = (h ~ (h >> 15)) & 0xffffffff
  return ((h >> 8) & 0xffffff) / 16777216
end

local function flowX(y, z, t)
  return math.sin(y * 3.1 + t * 1.3) + math.cos(z * 4.3 - t * 0.9) * 0.6
end

local function flowY(z, x, t)
  return math.sin(z * 2.9 + t * 1.1) * 0.7 + math.cos(x * 3.7 + t * 0.7) * 0.5
end

local function flowZ(x, y, t)
  return math.sin(x * 3.3 - t * 1.2) + math.cos(y * 4.1 + t * 1.4) * 0.6
end

-- Fabric BodyFrame stores the two texture axes and face normal for each pixel.
-- Each basis is right-handed: U cross V = N.
local FACE_BASIS = {
  front  = {-1, 0, 0,  0,-1, 0,  0, 0, 1},
  back   = { 1, 0, 0,  0,-1, 0,  0, 0,-1},
  right  = { 0, 0, 1,  0,-1, 0,  1, 0, 0},
  left   = { 0, 0,-1,  0,-1, 0, -1, 0, 0},
  top    = {-1, 0, 0,  0, 0, 1,  0, 1, 0},
  bottom = {-1, 0, 0,  0, 0,-1,  0,-1, 0}
}

local function addVoxel(x, y, z, color, index)
  local r0 = swarmHash(index, 1)
  local r1 = swarmHash(index, 2)
  local r2 = swarmHash(index, 3)
  local r3 = swarmHash(index, 4)
  local axisTheta = swarmHash(index, 5) * math.pi * 2
  local axisZ = swarmHash(index, 6) * 2 - 1
  local ring = math.sqrt(1 - axisZ * axisZ)
  voxels[#voxels + 1] = {
    x = x, y = y, z = z,
    px = x, py = y, pz = z,
    vx = 0, vy = 0, vz = 0,
    cohesion = 1, holdUntil = 0, pin = 1, form = 0,
    -- Same per-pixel activation timing as Fabric Swarm.beginMorphIn().
    activation = clamp(y / 1.71, 0, 1) * 0.5 + r0 * 0.12,
    nx = 0, ny = 0, nz = 1,
    r0 = r0, r1 = r1, r2 = r2, r3 = r3,
    spin = 0,
    spinX = ring * math.cos(axisTheta),
    spinY = ring * math.sin(axisTheta),
    spinZ = axisZ,
    spinRate = (4 + 9 * swarmHash(index, 7)) * (swarmHash(index, 8) < 0.5 and -1 or 1),
    color = color,
    size = BODY_SCALE / 16
  }
end

local function buildBody()
  voxels = {}
  for i, data in ipairs(SKIN_VOXELS) do
    addVoxel(data[1], data[2], data[3], data[4], i)
    local v = voxels[#voxels]
    v.alpha = data[5]
    v.layer = data[6]
    v.part = data[7] or "torso"
    v.face = data[8] or "front"
    local basis = FACE_BASIS[v.face] or FACE_BASIS.front
    v.ux, v.uy, v.uz = basis[1], basis[2], basis[3]
    v.bvx, v.bvy, v.bvz = basis[4], basis[5], basis[6]
    v.nx, v.ny, v.nz = basis[7], basis[8], basis[9]
    v.size = BODY_SCALE / 16
    v.baseColor = v.color
  end
end

local function clearNodes()
  for i = 1, #nodes do
    local node = nodes[i]
    if node and node:exists() then node:remove() end
  end
  nodes = {}
end

local function makeMesh()
  if not cubeMeshes.voxel then
    -- A unit voxel in local U/V/N coordinates; the node rotation follows BodyFrame axes.
    cubeMeshes.voxel = scene.mesh({{
      type = "box",
      size = {1, 1, 1},
      color = 0xFFFFFF
    }})
  end
  return cubeMeshes.voxel
end

local function worldPoint(x, y, z, px, py, pz, sy, cy)
  return px + x * cy + z * sy, py + y, pz - x * sy + z * cy
end

local function worldVector(x, y, z, limbAngle, sy, cy)
  local c, sn = math.cos(limbAngle or 0), math.sin(limbAngle or 0)
  local ly, lz = y * c - z * sn, y * sn + z * c
  return x * cy + lz * sy, ly, -x * sy + z * cy
end

local function rotateAround(x, y, z, ax, ay, az, angle)
  local c, sn = math.cos(angle), math.sin(angle)
  local dot = ax * x + ay * y + az * z
  local cx, cy, cz = ay * z - az * y, az * x - ax * z, ax * y - ay * x
  local k = 1 - c
  return x * c + cx * sn + ax * dot * k,
    y * c + cy * sn + ay * dot * k,
    z * c + cz * sn + az * dot * k
end

local function updateSpin(v, dt)
  local detach = math.min(1, (1 - (v.cohesion or 0)) * 1.5)
  v.spin = (v.spin or 0) + (v.spinRate or 0) * dt * detach
  local quarter = math.pi * 0.5
  local target = math.floor(v.spin / quarter + 0.5) * quarter
  local align = 1 - math.exp(-dt * 6 * (1 - detach))
  v.spin = v.spin + (target - v.spin) * align
end

local function voxelAxes(v, limbAngle, sy, cy)
  local ux, uy, uz = worldVector(v.ux, v.uy, v.uz, limbAngle, sy, cy)
  local vx, vy, vz = worldVector(v.bvx, v.bvy, v.bvz, limbAngle, sy, cy)
  local nx, ny, nz = worldVector(v.nx, v.ny, v.nz, limbAngle, sy, cy)
  -- Fabric rotates the three BodyFrame axes around each voxel's own world-space axis.
  local spinAngle = v.spin * (1 - (v.pin or 0))
  if math.abs(spinAngle) > 0.0001 then
    ux, uy, uz = rotateAround(ux, uy, uz, v.spinX, v.spinY, v.spinZ, spinAngle)
    vx, vy, vz = rotateAround(vx, vy, vz, v.spinX, v.spinY, v.spinZ, spinAngle)
    nx, ny, nz = rotateAround(nx, ny, nz, v.spinX, v.spinY, v.spinZ, spinAngle)
  end
  return ux, uy, uz, vx, vy, vz, nx, ny, nz
end

local function voxelRenderState(v, x, y, z, sy, cy, limbAngle)
  local idleSize = 0.78 * (0.85 + 0.3 * v.r0)
  local sizeFactor = 1 + (idleSize - 1) * v.form
  local depthFactor = 0.02 + 0.98 * v.form
  local size = v.size * sizeFactor
  local depth = v.size * depthFactor

  -- Fabric offsets the center by the unswiveled normal before applying voxel spin.
  local nxBase, nyBase, nzBase = worldVector(v.nx, v.ny, v.nz, limbAngle, sy, cy)
  local halfDepth = depth * 0.5
  local rx, ry, rz = x - nxBase * halfDepth, y - nyBase * halfDepth, z - nzBase * halfDepth

  local ux, uy, uz, vx, vy, vz, nx, ny, nz = voxelAxes(v, limbAngle, sy, cy)
  -- Matrix columns are U, V, N. Convert the exact basis to Minecraft Y-X-Z Euler angles.
  local yaw = math.atan(nx, nz)
  local pitch = math.asin(clamp(-ny, -1, 1))
  local roll = math.atan(uy, vy)

  -- VoxelMesher builds its cube from the three per-voxel basis axes.
  -- Zeus scene node rotations use Minecraft degrees, not Lua radians.
  local toDegrees = 180 / math.pi
  return rx, ry, rz, size, depth,
    yaw * toDegrees, pitch * toDegrees, roll * toDegrees
end

-- Zeus exposes the player's real yaw in degrees. Minecraft yaw 0 faces +Z;
-- our local skin front is +Z, so the model-space rotation uses the opposite sign.
local function facingYaw()
  return -math.rad(player.yaw())
end

local function updateBodyYaw(dt)
  local target = facingYaw()
  local delta = (target - bodyYaw + math.pi) % (math.pi * 2) - math.pi
  bodyYaw = bodyYaw + delta * (1 - math.exp(-dt * 24))
  bodySin, bodyCos = math.sin(bodyYaw), math.cos(bodyYaw)
end

local function animatedLocal(v, walkPhase, walkAmount, airborne, bodyBob)
  local x, y, z = v.x, v.y + bodyBob, v.z
  local angle = 0
  local stride = math.sin(walkPhase)
  local pY = 0
  local part = v.part
  local sneaking = player.isSneaking()
  local crouch = sneaking and 1 or 0

  -- Alex/Steve model pivots: shoulders at 1.5 blocks, hips at 0.75.
  -- Arms are 3 pixels wide on Alex; legs are 4 pixels wide.
  if part == "right_arm" or part == "right_sleeve" then
    pY = 1.5 * BODY_SCALE
    angle = stride * 0.62 * walkAmount
    if airborne then angle = angle - 0.48 end
    angle = angle + crouch * 0.18
  elseif part == "left_arm" or part == "left_sleeve" then
    pY = 1.5 * BODY_SCALE
    angle = -stride * 0.62 * walkAmount
    if airborne then angle = angle - 0.48 end
    angle = angle + crouch * 0.18
  elseif part == "right_leg" or part == "right_pants" then
    pY = 0.75 * BODY_SCALE
    angle = -stride * 0.78 * walkAmount
    if airborne then angle = 0.28 end
    angle = angle + crouch * 0.32
  elseif part == "left_leg" or part == "left_pants" then
    pY = 0.75 * BODY_SCALE
    angle = stride * 0.78 * walkAmount
    if airborne then angle = -0.28 end
    angle = angle + crouch * 0.32
  elseif part == "torso" or part == "jacket" then
    y = y - crouch * 0.08
    z = z + crouch * 0.08
  elseif part == "head" or part == "hat" then
    y = y - crouch * 0.08
    z = z + crouch * 0.08
  end

  if angle ~= 0 then
    local dy, dz = y - pY, z
    local c, sn = math.cos(angle), math.sin(angle)
    y = pY + dy * c - dz * sn
    z = dy * sn + dz * c
  end
  return x, y, z, angle
end

local function spawnNodes()
  clearNodes()
  local px, py, pz = player.pos()
  bodyYaw = facingYaw()
  bodySin, bodyCos = math.sin(bodyYaw), math.cos(bodyYaw)
  for i = 1, #voxels do
    local sy, cy = bodySin, bodyCos
    local v = voxels[i]
    local lx, ly, lz, limbAngle = animatedLocal(v, 0, 0, false, 0)
    v.limbAngle = limbAngle
    local wx, wy, wz = worldPoint(lx, ly, lz, px, py, pz, sy, cy)
    v.px, v.py, v.pz = wx, wy, wz
    local rx, ry, rz, sx, sz, yaw, pitch, roll = voxelRenderState(v, wx, wy, wz, sy, cy, limbAngle)
    nodes[i] = scene.add({
      mesh = makeMesh(),
      at = {rx, ry, rz},
      scale = {sx, sx, sz},
      color = v.color,
      -- Keep each voxel hidden until its own bottom-to-top activation.
      alpha = 0,
      yaw = yaw,
      pitch = pitch,
      roll = roll,
      bright = false,
      shadow = 0
    })
  end
end

local function beginMorphIn()
  active = true
  phase = "MORPH_IN"
  phaseTime = 0
  buildBody()
  if #voxels > 8192 then
    active = false
    phase = "HUMAN"
    showStatus("[SkinDeep] Pas assez de place pour afficher le corps complet. Désactive quelques mods 3D.")
    return
  end
  spawnNodes()
  player.setVisible(false)
end


local function transferWorldReady()
  if not game.inWorld() or not player.exists() then
    showStatus("[SkinDeep] Entre dans un monde avant d'utiliser cette capacité.")
    return false
  end
  if not game.supports("automation") then
    showStatus("[SkinDeep] Cette version de Zeus ne prend pas en charge l'automatisation nécessaire au transfert.")
    return false
  end
  return true
end

local function transferDestination()
  local ox, oy, oz = camera.pos()
  local dx, dy, dz = camera.direction()
  local hit = physics.raycast(ox, oy, oz, dx, dy, dz, 50)
  if not hit or hit.type ~= "block" then return nil end

  local fx, fy, fz
  if (hit.ny or 0) > 0.5 then
    fx, fy, fz = hit.x, hit.y, hit.z
  else
    local sx = hit.x + (hit.nx or 0) * 0.31
    local sy = hit.y + 1.81
    local sz = hit.z + (hit.nz or 0) * 0.31
    local floorHit = physics.raycast(sx, sy, sz, 0, -1, 0, 6)
    if not floorHit or floorHit.type ~= "block" then return nil end
    fx, fy, fz = floorHit.x, floorHit.y, floorHit.z
  end

  local function valid(x, y, z)
    local ex, ey, ez = player.eyePos()
    local distance = math.sqrt((x-ex)^2 + (y-ey)^2 + (z-ez)^2)
    return distance <= 51 and physics.free(x, y, z, 0.6, 1.8)
  end

  if valid(fx, fy, fz) then return fx, fy, fz end
  local cx, cz = math.floor(fx) + 0.5, math.floor(fz) + 0.5
  if valid(cx, fy, cz) then return cx, fy, cz end
  return nil
end

local function hideTransferPreview()
  for i = 1, #transferPreviewNodes do
    local node = transferPreviewNodes[i]
    if node and node:exists() then node:show(false) end
  end
end

local function transferPreviewDestination()
  -- Prefer the exact safe landing position used by the transfer.
  local x, y, z = transferDestination()
  if x then return x, y, z end

  -- Still show the player's ghost while aiming, even if the selected spot
  -- is not a valid landing position yet.
  local ox, oy, oz = camera.pos()
  local dx, dy, dz = camera.direction()
  local hit = physics.raycast(ox, oy, oz, dx, dy, dz, 50)
  if not hit or hit.type ~= "block" then return nil end

  local bx = hit.blockX or math.floor(hit.x)
  local by = hit.blockY or math.floor(hit.y)
  local bz = hit.blockZ or math.floor(hit.z)
  if (hit.ny or 0) > 0.5 then
    return bx + 0.5, by + 1, bz + 0.5
  end
  return bx + (hit.nx or 0) * 1.01 + 0.5, by + 1, bz + (hit.nz or 0) * 1.01 + 0.5
end

local function updateTransferMarker()
  if not transferAiming or not active or #voxels == 0 then
    hideTransferPreview()
    return
  end

  local x, y, z = transferPreviewDestination()
  if not x then
    hideTransferPreview()
    return
  end

  -- A translucent, full-colour copy of the player's voxel body replaces
  -- the old purple target sphere. It is posed and oriented like the player.
  local sy, cy = bodySin, bodyCos
  local count = 0
  for i = 1, #voxels, transferPreviewStride do
    count = count + 1
    local v = voxels[i]
    local lx, ly, lz, limbAngle = animatedLocal(v, gaitPhase, 0, false, 0)
    local wx, wy, wz = worldPoint(lx, ly, lz, x, y, z, sy, cy)
    local rx, ry, rz, sx, sz, yaw, pitch, roll =
      voxelRenderState(v, wx, wy, wz, sy, cy, limbAngle)
    local node = transferPreviewNodes[count]
    if not node or not node:exists() then
      node = scene.add({
        mesh = makeMesh(),
        at = {rx, ry, rz},
        scale = {sx, sx, sz},
        color = v.color,
        alpha = v.alpha * 0.72,
        blend = "alpha",
        yaw = yaw,
        pitch = pitch,
        roll = roll,
        bright = false,
        shadow = 0
      })
      transferPreviewNodes[count] = node
    else
      node:set({
        x = rx, y = ry, z = rz,
        scale = {sx, sx, sz},
        color = v.color,
        alpha = v.alpha * 0.72,
        blend = "alpha",
        yaw = yaw, pitch = pitch, roll = roll,
        visible = true
      })
    end
  end

  for i = count + 1, #transferPreviewNodes do
    local node = transferPreviewNodes[i]
    if node and node:exists() then node:show(false) end
  end
end

local function requestTransfer()
  if not transferWorldReady() then return end
  if not active or phase ~= "SWARM" then
    showStatus("[SkinDeep] Active d'abord la forme en essaim avec V.")
    return
  end
  if not transferAiming then
    transferAiming = true
    showStatus("[SkinDeep] Vise un bloc à 50 blocs maximum, puis appuie de nouveau sur J.")
    updateTransferMarker()
    return
  end

  local tx, ty, tz = transferDestination()
  transferAiming = false
  updateTransferMarker()
  if not tx then
    showStatus("[SkinDeep] Aucun emplacement libre valide dans cette direction.")
    return
  end

  local px, py, pz = player.pos()
  transfer = {x = tx, y = ty, z = tz, duration = 1.15}
  for i = 1, #voxels do
    local v = voxels[i]
    v.fromX, v.fromY, v.fromZ = v.px, v.py, v.pz
  end
  phase = "TRANSFER"
  phaseTime = 0
  showStatus("[SkinDeep] Transfert des voxels en cours.")
end

local function toggleClimb()
  if not active or phase ~= "SWARM" then
    showStatus("[SkinDeep] Active d'abord la forme en essaim avec V pour grimper.")
    return
  end
  if not game.supports("automation") then
    showStatus("[SkinDeep] L'escalade nécessite la permission automation.")
    return
  end
  climbEnabled = not climbEnabled
  if climbEnabled then
    showStatus("[SkinDeep] Escalade activée : approche-toi d'un mur, Espace pour monter, accroupi pour descendre.")
  else
    showStatus("[SkinDeep] Escalade désactivée.")
  end
end

local function updateClimb()
  if not climbEnabled then return end
  if not active or phase ~= "SWARM" or not player.exists() then
    climbEnabled = false
    return
  end

  local px, py, pz = player.pos()
  local yaw = math.rad(player.yaw())
  local fx, fz = -math.sin(yaw), math.cos(yaw)
  local hit = physics.raycast(px, py + 0.9, pz, fx, 0, fz, 0.85)
  if not hit or hit.type ~= "block" then
    local now = timer.time()
    if now >= climbNoticeCooldown then
      showStatus("[SkinDeep] Aucun mur devant toi.")
      climbNoticeCooldown = now + 1.5
    end
    return
  end

  local controls = player.controls()
  local forward = controls and (controls.forward or 0) or 0
  local strafe = controls and (controls.strafe or 0) or 0
  local jump = controls and controls.jump or false
  local sneak = controls and controls.sneak or false
  local nx, nz = hit.nx or 0, hit.nz or 0

  -- Project horizontal input onto the wall so movement stays tangent to it.
  local rx, rz = math.cos(yaw), math.sin(yaw)
  local wx = fx * forward + rx * strafe
  local wz = fz * forward + rz * strafe
  local into = wx * nx + wz * nz
  wx, wz = wx - nx * into, wz - nz * into
  local length = math.sqrt(wx * wx + wz * wz)
  if length > 1 then wx, wz = wx / length, wz / length end

  local speed = 0.10
  local vy = jump and 0.12 or (sneak and -0.12 or 0)
  player.setVelocity(wx * speed, vy, wz * speed)
end


local function itemIsProbablyBlock(item)
  if not item or not item.id then return false end
  local id = tostring(item.id)
  if id == "minecraft:water_bucket" then return false end
  local excluded = {
    "_sword$","_pickaxe$","_axe$","_shovel$","_hoe$","_helmet$",
    "_chestplate$","_leggings$","_boots$","_horse_armor$","_spawn_egg$",
    "_bucket$","_boat$","_chest_boat$","_minecart$","_sign$","_hanging_sign$",
    "_banner$","_bed$","_sherd$","_template$","_disc$","_record$",
    "_potion$","_fishing_rod$","_bow$","_crossbow$","_trident$","_shield$",
    "_elytra$","_shears$","_flint_and_steel$","_compass$","_clock$","_map$",
    "_book$","_name_tag$","_lead$","_saddle$","_totem_of_undying$",
    "_apple$","_stew$","_soup$","_bread$","_cookie$","_cake$","_pie$",
    "_fish$","_beef$","_porkchop$","_chicken$","_mutton$","_rabbit$",
    "_potato$","_carrot$","_melon_slice$","_berries$","_seeds$","_dye$",
    "_coal$","_ingot$","_nugget$","_gem$","_shard$","_dust$","_powder$",
    "_stick$","_string$","_feather$","_leather$","_paper$","_slime_ball$",
    "_ender_pearl$","_eye_of_ender$","_firework_rocket$","_firework_star$",
    "_bottle$","_honey_bottle$"
  }
  for _, pattern in ipairs(excluded) do
    if id:match(pattern) then return false end
  end
  return id:match("^minecraft:") ~= nil or id:match("^[%w_%-]+:") ~= nil
end

local function disguisePalette(id, water)
  if water then return 0x5798D5 end
  local key = tostring(id or ""):lower()
  if key:find("grass") or key:find("moss") or key:find("leaves") then return 0x6C9B45 end
  if key:find("dirt") or key:find("mud") or key:find("podzol") then return 0x8B6545 end
  if key:find("sand") or key:find(" sandstone") or key:find("sandstone") then return 0xD5C080 end
  if key:find("oak") or key:find("spruce") or key:find("birch") or key:find("wood") or key:find("planks") then return 0xA47A4C end
  if key:find("deepslate") or key:find("blackstone") then return 0x55545C end
  if key:find("wool") or key:find("concrete") or key:find("terracotta") then return 0xA5A0A0 end
  if key:find("glass") or key:find("ice") then return 0x9CC8D8 end
  if key:find("bricks") or key:find("brick") then return 0xA45D4E end
  local h = 0
  for i = 1, #key do h = (h * 31 + key:byte(i)) & 0xffffff end
  local r = 95 + (h & 0x7f)
  local g = 95 + ((h >> 7) & 0x7f)
  local b = 95 + ((h >> 14) & 0x7f)
  return (r << 16) | (g << 8) | b
end

local function shadeColor(color, factor)
  local r = math.floor(((color >> 16) & 255) * factor)
  local g = math.floor(((color >> 8) & 255) * factor)
  local b = math.floor((color & 255) * factor)
  return (clamp(r,0,255) << 16) | (clamp(g,0,255) << 8) | clamp(b,0,255)
end

local function appendDisguiseFace(out, x1, y1, z1, x2, y2, z2, face, color)
  local a, b, nx, ny, nz, shade
  if face == "west" then
    a, b, nx, ny, nz, shade = math.max(1,math.ceil((z2-z1)*16)), math.max(1,math.ceil((y2-y1)*16)), -1,0,0,0.78
  elseif face == "east" then
    a, b, nx, ny, nz, shade = math.max(1,math.ceil((z2-z1)*16)), math.max(1,math.ceil((y2-y1)*16)), 1,0,0,0.78
  elseif face == "north" then
    a, b, nx, ny, nz, shade = math.max(1,math.ceil((x2-x1)*16)), math.max(1,math.ceil((y2-y1)*16)), 0,0,-1,0.88
  elseif face == "south" then
    a, b, nx, ny, nz, shade = math.max(1,math.ceil((x2-x1)*16)), math.max(1,math.ceil((y2-y1)*16)), 0,0,1,1.0
  elseif face == "down" then
    a, b, nx, ny, nz, shade = math.max(1,math.ceil((x2-x1)*16)), math.max(1,math.ceil((z2-z1)*16)), 0,-1,0,0.58
  else
    a, b, nx, ny, nz, shade = math.max(1,math.ceil((x2-x1)*16)), math.max(1,math.ceil((z2-z1)*16)), 0,1,0,1.12
  end
  for j = 0, b - 1 do
    for i = 0, a - 1 do
      local x, y, z
      if face == "west" then
        x,y,z = x1 + 0.03125, y1 + (j+0.5)*(y2-y1)/b, z1 + (i+0.5)*(z2-z1)/a
      elseif face == "east" then
        x,y,z = x2 - 0.03125, y1 + (j+0.5)*(y2-y1)/b, z1 + (i+0.5)*(z2-z1)/a
      elseif face == "north" then
        x,y,z = x1 + (i+0.5)*(x2-x1)/a, y1 + (j+0.5)*(y2-y1)/b, z1 + 0.03125
      elseif face == "south" then
        x,y,z = x1 + (i+0.5)*(x2-x1)/a, y1 + (j+0.5)*(y2-y1)/b, z2 - 0.03125
      elseif face == "down" then
        x,y,z = x1 + (i+0.5)*(x2-x1)/a, y1 + 0.03125, z1 + (j+0.5)*(z2-z1)/b
      else
        x,y,z = x1 + (i+0.5)*(x2-x1)/a, y2 - 0.03125, z1 + (j+0.5)*(z2-z1)/b
      end
      out[#out+1] = {x=x,y=y,z=z,color=shadeColor(color,shade),nx=nx,ny=ny,nz=nz,face=face,u=(i+0.5)/a,v=(j+0.5)/b}
    end
  end
end

local function buildDisguiseTargets(cellX, cellY, cellZ, blockId, water)
  local targets = {}
  if water then
    local waterColor = 0x5798D5
    for z = 0, 47 do
      for x = 0, 47 do
        local wave = 0.006 * math.sin(x * 0.55) * math.cos(z * 0.43)
        targets[#targets+1] = {
          x=cellX+(x+0.5)/48, y=cellY+0.035+wave,
          z=cellZ+(z+0.5)/48,
          color=shadeColor(waterColor,0.88+0.12*math.sin((x+z)*0.18))
        }
      end
    end
    return targets
  end

  local boxes = nil
  local nearby = nil
  local ok, found = pcall(function()
    return world.find({blockId},{radius=16,limit=1})
  end)
  if ok and found and found[1] then nearby = found[1] end
  if nearby then
    local okInfo, info = pcall(function()
      return world.blockInfo(nearby.x,nearby.y,nearby.z)
    end)
    if okInfo and info then boxes = info.outline end
    if (not boxes or #boxes == 0) and okInfo and info then boxes = info.boxes end
  end

  local color = disguisePalette(blockId,false)
  if not boxes or #boxes == 0 then
    boxes = {{x1=0,y1=0,z1=0,x2=1,y2=1,z2=1}}
    showStatus("[SkinDeep] Forme de bloc approximative : aucun modèle voisin à analyser.")
  end

  for _, box in ipairs(boxes) do
    local x1,y1,z1 = box.x1 or 0, box.y1 or 0, box.z1 or 0
    local x2,y2,z2 = box.x2 or 1, box.y2 or 1, box.z2 or 1
    if math.abs(x1)>1.1 or math.abs(x2)>1.1 then x1,x2=x1-nearby.x,x2-nearby.x end
    if math.abs(y1)>1.1 or math.abs(y2)>1.1 then y1,y2=y1-nearby.y,y2-nearby.y end
    if math.abs(z1)>1.1 or math.abs(z2)>1.1 then z1,z2=z1-nearby.z,z2-nearby.z end
    x1,x2=clamp(x1,0,1),clamp(x2,0,1)
    y1,y2=clamp(y1,0,1),clamp(y2,0,1)
    z1,z2=clamp(z1,0,1),clamp(z2,0,1)
    if x2>x1 and y2>y1 and z2>z1 then
      appendDisguiseFace(targets,x1,y1,z1,x2,y2,z2,"west",color)
      appendDisguiseFace(targets,x1,y1,z1,x2,y2,z2,"east",color)
      appendDisguiseFace(targets,x1,y1,z1,x2,y2,z2,"north",color)
      appendDisguiseFace(targets,x1,y1,z1,x2,y2,z2,"south",color)
      appendDisguiseFace(targets,x1,y1,z1,x2,y2,z2,"down",color)
      appendDisguiseFace(targets,x1,y1,z1,x2,y2,z2,"up",color)
    end
  end
  if #targets == 0 then
    appendDisguiseFace(targets,0,0,0,1,1,1,"west",color)
    appendDisguiseFace(targets,0,0,0,1,1,1,"east",color)
    appendDisguiseFace(targets,0,0,0,1,1,1,"north",color)
    appendDisguiseFace(targets,0,0,0,1,1,1,"south",color)
    appendDisguiseFace(targets,0,0,0,1,1,1,"down",color)
    appendDisguiseFace(targets,0,0,0,1,1,1,"up",color)
  end
  -- Keep source coordinates before moving the disguise to the player's cell.
  -- The render hook samples the real block pixels at these exact face positions.
  for _, target in ipairs(targets) do
    if nearby then
      target.sourceX = nearby.x + target.x
      target.sourceY = nearby.y + target.y
      target.sourceZ = nearby.z + target.z
    end
    target.x = target.x + cellX
    target.y = target.y + cellY
    target.z = target.z + cellZ
  end
  return targets, nearby
end

local function captureDisguiseTexture(view)
  if not disguiseCapturePending or not disguiseCaptureSource then return end
  local ok, sampled = pcall(function()
    if not gl or not gl.available or not gl.available() then
      error("API WebGL indisponible")
    end

    -- camera.project returns GUI pixels, while readPixels uses framebuffer pixels.
    local width, height = view.width, view.height
    if not width or not height or width < 1 or height < 1 then
      width, height = gl.size()
    end
    local guiWidth, guiHeight = game.width(), game.height()
    if not width or not height or not guiWidth or not guiHeight or guiWidth < 1 or guiHeight < 1 then
      error("dimensions écran invalides")
    end

    -- One reusable RGBA pixel buffer. gl.u8 expects a value table, not a byte count.
    local pixel = gl.u8{0, 0, 0, 0}
    local count = 0
    local total = #disguiseTargets
    local stride = math.max(1, math.ceil(total / 1200))
    for index = 1, total, stride do
      local target = disguiseTargets[index]
      if target and target.sourceX then
        local sx, sy, depth = camera.project(target.sourceX, target.sourceY, target.sourceZ)
        if sx and sy and (depth == nil or depth >= 0) then
          local fx = math.floor(sx * width / guiWidth)
          local fy = height - 1 - math.floor(sy * height / guiHeight)
          if fx >= 0 and fx < width and fy >= 0 and fy < height then
            gl.readPixels(fx, fy, 1, 1, gl.RGBA, gl.UNSIGNED_BYTE, pixel)
            local red, green, blue, alpha = pixel[1], pixel[2], pixel[3], pixel[4]
            if alpha and alpha > 16 then
              target.color = (red << 16) | (green << 8) | blue
              target.sampled = true
              count = count + 1
            end
          end
        end
      end
    end

    -- Push the captured colors into the actual voxel records used by scene nodes.
    for i, v in ipairs(voxels) do
      local targetIndex = ((i - 1) * 7919 % total) + 1
      local target = disguiseTargets[targetIndex]
      if target and target.sampled then
        v.disguiseColor = target.color
      end
    end
    return count
  end)

  disguiseCapturePending = false
  if ok and sampled and sampled > 0 then
    showStatus("[SkinDeep] Texture capturée : " .. tostring(sampled) .. " points de couleur.")
  else
    showStatus("[SkinDeep] Capture impossible : couleurs de secours conservées.")
    if not ok then mod.log("SkinDeep texture capture: " .. tostring(sampled)) end
  end
end

events.on("render_world", function(view)
  captureDisguiseTexture(view)
end)

local function clearDisguiseProxy()
  if disguiseProxy and disguiseProxy:exists() then disguiseProxy:remove() end
  disguiseProxy = nil
end

local function startDisguise()
  if not active or phase ~= "SWARM" then
    showStatus("[SkinDeep] Active d'abord la forme en essaim avec V.")
    return
  end
  if not game.supports("automation") then
    showStatus("[SkinDeep] La dissimulation nécessite la permission automation.")
    return
  end
  if not gl or not gl.available or not gl.available() then
    showStatus("[SkinDeep] Autorise la permission gl dans Zeus pour capturer les textures.")
    return
  end

  local main = player.heldItem()
  local off = player.offhandItem()
  local water = (main and main.id == "minecraft:water_bucket") or (off and off.id == "minecraft:water_bucket")
  local chosen = itemIsProbablyBlock(main) and main or (itemIsProbablyBlock(off) and off or nil)
  if not water and not chosen then
    showStatus("[SkinDeep] Tiens un bloc ou un seau d'eau pour te dissimuler.")
    return
  end

  local px,py,pz = player.pos()
  local cx,cy,cz = math.floor(px),math.floor(py+0.45),math.floor(pz)
  local ok, here = pcall(function() return world.blockInfo(cx,cy,cz) end)
  if not ok or not here or not here.replaceable then
    showStatus("[SkinDeep] Il n'y a pas assez de place dans ce bloc.")
    return
  end
  local okGround, below = pcall(function() return world.blockInfo(cx,cy-1,cz) end)
  if not okGround or not below or not below.boxes or #below.boxes == 0 then
    showStatus("[SkinDeep] Tu dois être sur un sol solide pour te dissimuler.")
    return
  end

  disguiseWater = water and true or false
  local blockId = chosen and chosen.id or "minecraft:water"
  disguiseTargets, disguiseCaptureSource = buildDisguiseTargets(cx,cy,cz,blockId,disguiseWater)
  disguiseCapturePending = not disguiseWater and disguiseCaptureSource ~= nil
  if not disguiseCapturePending and not disguiseWater then
    showStatus("[SkinDeep] Aucun bloc source visible à analyser : couleurs de secours utilisées.")
  end
  if #disguiseTargets == 0 then
    showStatus("[SkinDeep] Impossible de construire cette forme.")
    return
  end

  disguiseCell = {x=cx,y=cy,z=cz}
  disguiseActive = true
  phase = "DISGUISE_IN"
  phaseTime = 0
  player.freeze(true)
  player.setVelocity(0,0,0)
  for i,v in ipairs(voxels) do
    local t = disguiseTargets[((i-1)*7919 % #disguiseTargets)+1]
    v.disguiseFromX,v.disguiseFromY,v.disguiseFromZ = v.px,v.py,v.pz
    v.disguiseTargetX,v.disguiseTargetY,v.disguiseTargetZ = t.x,t.y,t.z
    v.disguiseColor = t.color
  end
  showStatus(disguiseWater and "[SkinDeep] Dissimulation en flaque d'eau." or "[SkinDeep] Dissimulation en bloc.")
end

local function stopDisguise()
  if phase ~= "DISGUISED" then
    if phase == "DISGUISE_IN" then
      showStatus("[SkinDeep] La transformation en bloc est encore en cours.")
    else
      showStatus("[SkinDeep] Tu n'es pas dissimulé.")
    end
    return
  end
  phase = "DISGUISE_OUT"
  phaseTime = 0
  for _,v in ipairs(voxels) do
    v.disguiseFromX,v.disguiseFromY,v.disguiseFromZ = v.px,v.py,v.pz
  end
  showStatus("[SkinDeep] Retour à la forme en essaim.")
end

local function toggleDisguise()
  if phase == "DISGUISED" then
    stopDisguise()
  elseif phase == "DISGUISE_IN" or phase == "DISGUISE_OUT" then
    showStatus("[SkinDeep] Attends la fin de la transformation.")
  else
    startDisguise()
  end
end

local function updateDisguiseVoxels(px,py,pz,sy,cy,walkPhase,walkAmount,airborne,bodyBob)
  local entering = phase == "DISGUISE_IN"
  local leaving = phase == "DISGUISE_OUT"
  for i = 1, math.min(#nodes,#voxels) do
    local v = voxels[i]
    local p,tx,ty,tz,color
    local voxelOpacity = 1
    if entering then
      local h = clamp(v.y/1.71,0,1)
      p = smooth((phaseTime-h*0.12)/0.62)
      tx,ty,tz = v.disguiseTargetX,v.disguiseTargetY,v.disguiseTargetZ
      color = v.disguiseColor
      voxelOpacity = 1 - smooth((phaseTime - 0.55) / 0.24)
    elseif leaving then
      p = smooth(phaseTime/0.78)
      local lx,ly,lz = animatedLocal(v,walkPhase,walkAmount,airborne,bodyBob)
      tx,ty,tz = worldPoint(lx,ly,lz,px,py,pz,sy,cy)
      color = v.baseColor
      voxelOpacity = p
    else
      p = 1
      voxelOpacity = 1
      tx,ty,tz = v.disguiseTargetX,v.disguiseTargetY,v.disguiseTargetZ
      color = v.disguiseColor
    end
    if entering or leaving then
      v.px = v.disguiseFromX + (tx-v.disguiseFromX)*p
      v.py = v.disguiseFromY + (ty-v.disguiseFromY)*p
      v.pz = v.disguiseFromZ + (tz-v.disguiseFromZ)*p
    else
      v.px,v.py,v.pz = tx,ty,tz
    end
    local node = nodes[i]
    if node and node:exists() then
      node:set({
        x=v.px,y=v.py,z=v.pz,
        scale={1/16,1/16,1/16},
        color=color,
        alpha=v.alpha * voxelOpacity,
        yaw=0,pitch=0,roll=0,
        visible=true
      })
    end
  end
  if entering and phaseTime >= 0.82 then
    phase = "DISGUISED"
    phaseTime = 0
    showStatus("[SkinDeep] Dissimilation active. Appuie sur B pour redevenir un essaim.")
  elseif leaving and phaseTime >= 0.82 then
    phase = "SWARM"
    phaseTime = 0
    disguiseActive = false
    disguiseTargets = {}
    disguiseCell = nil
    clearDisguiseProxy()
    player.freeze(false)
    showStatus("[SkinDeep] Tu as repris ta forme en essaim.")
  end
end

local function requestToggle()
  if phase == "DISGUISED" or phase == "DISGUISE_IN" or phase == "DISGUISE_OUT" then
    showStatus("[SkinDeep] Appuie sur B pour quitter la dissimulation.")
    return
  end
  if not game.inWorld() or not player.exists() then
    showStatus("[SkinDeep] Entre dans un monde avant d'utiliser V.")
    return
  end
  if not game.supports("scene") or not scene.available() then
    showStatus("[SkinDeep] Le rendu 3D Zeus n'est pas disponible.")
    return
  end
  if not active then
    beginMorphIn()
    showStatus("[SkinDeep] Transformation en cours.")
  elseif phase == "TRANSFER" then
    showStatus("[SkinDeep] Attends la fin du transfert.")
  elseif phase == "MORPH_OUT" then
    phase = "SWARM"
    phaseTime = 0
    showStatus("[SkinDeep] Transformation maintenue.")
  else
    phase = "MORPH_OUT"
    phaseTime = 0
    showStatus("[SkinDeep] Retour à la forme humaine.")
  end
end

local function launch(v, time)
  v.activation = -1
  local speed = 0.6 + 1.8 * v.r1
  local length = math.sqrt(v.nx * v.nx + v.ny * v.ny + v.nz * v.nz) + 0.000001
  v.vx = v.nx / length * speed
  v.vy = v.ny / length * speed + 0.4 * v.r2
  v.vz = v.nz / length * speed
  v.cohesion = 0
  v.holdUntil = time + 0.08 + 0.3 * v.r3
end

local function updateVoxel(v, index, dt, time, moveX, moveY, moveZ, wake, airborne, morphOut, px, py, pz, sy, cy, walkPhase, walkAmount, bodyBob)
  local lx, ly, lz, limbAngle = animatedLocal(v, walkPhase, walkAmount, airborne, bodyBob)
  v.limbAngle = limbAngle
  local tx, ty, tz = worldPoint(lx, ly, lz, px, py, pz, sy, cy)

  if not morphOut and v.activation >= 0 then
    if phaseTime < v.activation then
      v.px, v.py, v.pz = tx, ty, tz
      v.vx, v.vy, v.vz = 0, 0, 0
      v.pin = 1
      return
    end
    launch(v, time)
  end

  local pinGoal = 0
  if morphOut then
    -- Exact Swarm.morphOutPin timing: height * 0.45 + r0 * 0.1,
    -- followed by a 0.4 s smoothstep. This progresses from feet upward.
    local height = clamp(v.y / 1.71, 0, 1)
    local start = height * 0.45 + v.r0 * 0.1
    pinGoal = smooth((phaseTime - start) / 0.4)
  end
  local pinRelease = 1 - math.exp(-dt * 4)
  local formEase = 1 - math.exp(-dt * 7)
  if pinGoal >= v.pin then
    v.pin = pinGoal
  else
    v.pin = v.pin + (pinGoal - v.pin) * pinRelease
  end
  local formGoal = morphOut and (1 - pinGoal) or 1
  v.form = math.min(v.form + (formGoal - v.form) * formEase, 1 - v.pin)

  if morphOut and v.pin > 0.995 then
    v.px, v.py, v.pz = tx, ty, tz
    v.vx, v.vy, v.vz = 0, 0, 0
    updateSpin(v, dt)
    return
  end

  local rest = 1
  if not morphOut then
    rest = rest - wake * (v.r2 ^ 2.5) * 0.85
    if airborne then rest = math.min(rest, 0.55 + 0.45 * v.r0) end
    if v.r3 > 0.965 then rest = math.min(rest, 0.55) end
  end
  if time >= v.holdUntil then
    local rate = 3.5 * (rest < v.cohesion and 3 or 1)
    v.cohesion = v.cohesion + (rest - v.cohesion) * (1 - math.exp(-dt * rate))
  end

  local c = v.cohesion
  -- Port of Swarm.integrate(): ordinary body-motion inheritance.
  local inherit = 0.4 + 0.6 * c
  v.px = v.px - moveX * (1 - inherit)
  v.py = v.py - moveY * (1 - inherit)
  v.pz = v.pz - moveZ * (1 - inherit)

  -- Same spring, damping and FlowField integration as the Fabric Swarm.
  local stiffness = (7 + (260 - 7) * c * c) * (0.75 + 0.5 * v.r0)
  local dampingRatio = 0.5 + 0.4 * c
  local damping = 2 * math.sqrt(stiffness) * dampingRatio + (1 - c) * 1.4
  local flow = 3.2 * (1 - c)
  local t = time + v.r0 * 10
  local ax = stiffness * (tx - v.px) + flow * flowX(v.py, v.pz, t)
  local ay = stiffness * (ty - v.py) + flow * flowY(v.pz, v.px, t)
  local az = stiffness * (tz - v.pz) + flow * flowZ(v.px, v.py, t)
  local denominator = 1 + dt * damping + dt * dt * stiffness
  v.vx = (v.vx + dt * ax) / denominator
  v.vy = (v.vy + dt * ay) / denominator
  v.vz = (v.vz + dt * az) / denominator
  v.px = v.px + v.vx * dt
  v.py = v.py + v.vy * dt
  v.pz = v.pz + v.vz * dt
  updateSpin(v, dt)
end

local function update(dt)
  if not active or not player.exists() then return end
  dt = clamp(dt or 0.05, 0, 0.1)
  if dt <= 0 then return end
  updateBodyYaw(dt)
  local px, py, pz = player.pos()
  local sy, cy = bodySin, bodyCos
  local moveX, moveY, moveZ = 0, 0, 0
  if lastX then
    moveX, moveY, moveZ = px - lastX, py - lastY, pz - lastZ
  end
  if moveX * moveX + moveY * moveY + moveZ * moveZ > 36 then
    for i = 1, #voxels do
      local v = voxels[i]
      local tx, ty, tz = worldPoint(v.x, v.y, v.z, px, py, pz, sy, cy)
      v.px, v.py, v.pz = tx, ty, tz
      v.vx, v.vy, v.vz = 0, 0, 0
    end
    moveX, moveY, moveZ = 0, 0, 0
  end
  local ease = 1 - math.exp(-dt * 10)
  if lastX and dt > 0 then
    velX = velX + (moveX / dt - velX) * ease
    velY = velY + (moveY / dt - velY) * ease
    velZ = velZ + (moveZ / dt - velZ) * ease
  end
  local horizontalSpeed = math.sqrt(velX * velX + velZ * velZ)
  local wake = clamp((horizontalSpeed - 2.5) / 5.5, 0, 1)
  local airborne = not player.isOnGround()
  local walkAmount = clamp(horizontalSpeed / 4.3, 0, 1)
  gaitPhase = gaitPhase + horizontalSpeed * 3.4 * dt
  local walkPhase = gaitPhase
  local stride = math.sin(walkPhase)
  local bodyBob = math.abs(math.sin(walkPhase * 2)) * 0.035 * walkAmount
  bodyBob = bodyBob + math.sin(clock * 2.0) * 0.004 * (1 - walkAmount)
  if player.isSneaking() then bodyBob = bodyBob - 0.08 end
  if airborne then bodyBob = bodyBob - 0.035 end
  clock = clock + dt
  phaseTime = phaseTime + dt

  updateClimb()
  updateTransferMarker()
  if phase == "DISGUISE_IN" or phase == "DISGUISED" or phase == "DISGUISE_OUT" then
    updateDisguiseVoxels(px,py,pz,sy,cy,walkPhase,walkAmount,airborne,bodyBob)
    lastX,lastY,lastZ = px,py,pz
    return
  end
  for i = 1, math.min(#nodes, #voxels) do
    local v = voxels[i]
    if phase == "TRANSFER" and transfer then
      local lx, ly, lz, limbAngle = animatedLocal(v, walkPhase, walkAmount, airborne, bodyBob)
      v.limbAngle = limbAngle
      local tx, ty, tz = worldPoint(lx, ly, lz, transfer.x, transfer.y, transfer.z, sy, cy)
      local progress = smooth(clamp((phaseTime - v.r0 * 0.16) / 0.92, 0, 1))
      local arc = math.sin(progress * math.pi) * (0.28 + 0.32 * v.r1)
      v.px = v.fromX + (tx - v.fromX) * progress
      v.py = v.fromY + (ty - v.fromY) * progress + arc
      v.pz = v.fromZ + (tz - v.fromZ) * progress
      v.pin = 0
      v.form = 1
      v.cohesion = 0
      updateSpin(v, dt)
    elseif phase == "SWARM" then
      local lx, ly, lz, limbAngle = animatedLocal(v, walkPhase, walkAmount, airborne, bodyBob)
      v.limbAngle = limbAngle
      local tx, ty, tz = worldPoint(lx, ly, lz, px, py, pz, sy, cy)
      v.px, v.py, v.pz = tx, ty, tz
      v.vx, v.vy, v.vz = 0, 0, 0
      local rest = 1 - wake * (v.r2 ^ 2.5) * 0.85
      if airborne then rest = math.min(rest, 0.55 + 0.45 * v.r0) end
      if v.r3 > 0.965 then rest = math.min(rest, 0.55) end
      if clock >= v.holdUntil then
        local rate = 3.5 * (rest < v.cohesion and 3 or 1)
        v.cohesion = v.cohesion + (rest - v.cohesion) * (1 - math.exp(-dt * rate))
      end
      -- Fabric drives form to 1 throughout MORPH_IN and SWARM.
      v.pin = 0
      v.form = math.min(v.form + (1 - v.form) * (1 - math.exp(-dt * 7)), 1)
      updateSpin(v, dt)
    else
      updateVoxel(v, i, dt, clock, moveX, moveY, moveZ, wake, airborne, phase == "MORPH_OUT", px, py, pz, sy, cy, walkPhase, walkAmount, bodyBob)
    end
    local node = nodes[i]
    if node and node:exists() then
      local rx, ry, rz, sx, sz, yaw, pitch, roll =
        voxelRenderState(v, v.px, v.py, v.pz, sy, cy, v.limbAngle or 0)
      node:set({
        x = rx, y = ry, z = rz,
        yaw = yaw, pitch = pitch, roll = roll,
        scale = {sx, sx, sz},
        -- form rises only after this voxel's Fabric activation time.
        alpha = v.alpha * smooth(v.form)
      })
    end
  end
  lastX, lastY, lastZ = px, py, pz

  if phase == "TRANSFER" and transfer and phaseTime >= 1.15 then
    local tx, ty, tz = transfer.x, transfer.y, transfer.z
    local ok, err = pcall(function()
      -- automation exposes setPosition on servers; the server remains authoritative
      -- and may correct the position if it does not accept the move.
      player.setPosition(tx, ty, tz)
    end)
    transfer = nil
    phase = "SWARM"
    phaseTime = 0
    if ok then
      lastX, lastY, lastZ = player.pos()
      showStatus("[SkinDeep] Demande de transfert envoyée. Le serveur peut encore corriger ta position.")
    else
      showStatus("[SkinDeep] Le transfert a été refusé par Zeus : " .. tostring(err))
    end
  elseif phase == "MORPH_IN" and phaseTime >= 0.9 then
    phase = "SWARM"
    phaseTime = 0
  elseif phase == "MORPH_OUT" and phaseTime >= 1.0 then
    clearNodes()
    active = false
    phase = "HUMAN"
    phaseTime = 0
    player.setVisible(true)
  end
end

keys.bind({
  id = "skindeep.transfer",
  label = "SkinDeep : transfert",
  default = "j",
  description = "Affiche ton aperçu en voxels à destination puis transfère l'essaim",
  onPress = requestTransfer
})

keys.bind({
  id = "skindeep.disguise",
  label = "SkinDeep : dissimulation",
  default = "b",
  description = "Se dissimuler dans le bloc tenu ou dans l'eau, puis reprendre la forme essaim",
  onPress = toggleDisguise
})

keys.bind({
  id = "skindeep.climb",
  label = "SkinDeep : escalade",
  default = "g",
  description = "Activer ou désactiver l'escalade sur les murs en forme essaim",
  onPress = toggleClimb
})

keys.bind({
  id = "skindeep.toggle",
  label = "SkinDeep : transformation",
  default = "v",
  description = "Activer ou désactiver la transformation SkinDeep",
  onPress = requestToggle
})

events.on("tick", function()
  update(1 / 20)
end)

-- Keep the player still while the voxel swarm travels. This uses the
-- automation movement event rather than player.hold(), which is own-world only.
events.on("move", function(e)
  if phase == "TRANSFER" then e:cancel() end
end)

events.on("frame", function(dt)
  -- The game tick remains the authoritative simulation step.
end)

events.on("world_leave", function()
  clearNodes()
  pcall(function() player.hold() end)
  active = false
  phase = "HUMAN"
  phaseTime = 0
  transferAiming = false
  transfer = nil
  climbEnabled = false
  disguiseActive = false
  disguiseTargets = {}
  disguiseCell = nil
  disguiseCapturePending = false
  disguiseCaptureSource = nil
  clearDisguiseProxy()
  pcall(function() player.freeze(false) end)
  for i = 1, #transferPreviewNodes do
    local node = transferPreviewNodes[i]
    if node and node:exists() then node:remove() end
  end
  transferPreviewNodes = {}
  lastX, lastY, lastZ = nil, nil, nil
  gaitPhase = 0
end)

events.on("unload", function()
  clearNodes()
  clearDisguiseProxy()
  if player.exists() then
    pcall(function() player.hold() end)
    pcall(function() player.freeze(false) end)
    player.setVisible(true)
  end
  for i = 1, #transferPreviewNodes do
    local node = transferPreviewNodes[i]
    if node and node:exists() then node:remove() end
  end
  transferPreviewNodes = {}
end)

mod.log("SkinDeep Lua voxel skin loaded. Press V in a world.")
