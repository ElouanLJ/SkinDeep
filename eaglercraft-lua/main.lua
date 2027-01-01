local active = false
local phase = "HUMAN"
local phaseTime = 0
local clock = 0
local voxels = {}
local nodes = {}
local cubeMesh = nil
local lastX, lastY, lastZ = nil, nil, nil
local velX, velY, velZ = 0, 0, 0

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

local function addVoxel(x, y, z, color, index)
  local r0 = swarmHash(index, 1)
  local r1 = swarmHash(index, 2)
  local r2 = swarmHash(index, 3)
  local r3 = swarmHash(index, 4)
  local nx, ny, nz = x, y - 0.95, z
  local length = math.sqrt(nx * nx + ny * ny + nz * nz) + 0.000001
  voxels[#voxels + 1] = {
    x = x, y = y, z = z,
    px = x, py = y, pz = z,
    vx = 0, vy = 0, vz = 0,
    cohesion = 1, holdUntil = 0, pin = 1, form = 0,
    activation = y * 0.5 + r0 * 0.12,
    nx = nx / length, ny = ny / length, nz = nz / length,
    r0 = r0, r1 = r1, r2 = r2, r3 = r3,
    spin = 0,
    spinRate = (4 + 9 * swarmHash(index, 7)) * (swarmHash(index, 8) < 0.5 and -1 or 1),
    color = color,
    size = 0.061
  }
end

local function buildBody()
  voxels = {}
  local seed = 0
  local function box(x0, y0, z0, w, h, d, palette)
    for y = 0, h - 1 do
      for x = 0, w - 1 do
        for z = 0, d - 1 do
          seed = seed + 1
          local edge = x == 0 or x == w - 1 or y == 0 or y == h - 1 or z == 0 or z == d - 1
          if edge or ((x * 7 + y * 11 + z * 13) % 4 == 0) then
            local color = palette[(seed % #palette) + 1]
            addVoxel(x0 + (x - (w - 1) / 2) * 0.0625,
              y0 + y * 0.0625, z0 + (z - (d - 1) / 2) * 0.0625, color, seed - 1)
          end
        end
      end
    end
  end
  local skin = {0xE7B98F, 0xDDA77D, 0xF0C9A2, 0xC98F68}
  local shirt = {0x4B78C2, 0x3D68B0, 0x5D8BD0, 0x355B9B}
  local pants = {0x34445F, 0x405572, 0x29384F}
  local shoes = {0x292929, 0x414141}
  box(0, 1.50, 0, 8, 8, 8, skin)
  box(0, 0.75, 0, 8, 12, 4, shirt)
  box(-0.375, 0.76, 0, 4, 12, 4, skin)
  box(0.375, 0.76, 0, 4, 12, 4, skin)
  box(-0.125, 0.00, 0, 4, 12, 4, pants)
  box(0.125, 0.00, 0, 4, 12, 4, pants)
  box(-0.125, -0.02, 0, 4, 2, 5, shoes)
  box(0.125, -0.02, 0, 4, 2, 5, shoes)
end

local function clearNodes()
  for i = 1, #nodes do
    local node = nodes[i]
    if node and node:exists() then node:remove() end
  end
  nodes = {}
end

local function makeMesh()
  if not cubeMesh then
    cubeMesh = scene.mesh({{type = "box", size = {1, 1, 1}, color = 0xFFFFFF}})
  end
end

local function worldPoint(x, y, z, px, py, pz, sy, cy)
  return px + x * cy - z * sy, py + y, pz + x * sy + z * cy
end

local function spawnNodes()
  clearNodes()
  makeMesh()
  local px, py, pz = player.pos()
  local yaw = math.rad(player.yaw())
  local sy, cy = math.sin(yaw), math.cos(yaw)
  for i = 1, #voxels do
    local v = voxels[i]
    local wx, wy, wz = worldPoint(v.x, v.y, v.z, px, py, pz, sy, cy)
    v.px, v.py, v.pz = wx, wy, wz
    nodes[i] = scene.add({
      mesh = cubeMesh,
      at = {wx, wy, wz},
      scale = v.size,
      color = v.color,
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
  if scene.count() + #voxels > 8192 then
    active = false
    phase = "HUMAN"
    chat.print("[SkinDeep] Pas assez de place pour afficher le corps complet. Désactive quelques mods 3D.")
    return
  end
  spawnNodes()
  player.setVisible(false)
end

local function requestToggle()
  if not game.inWorld() or not player.exists() then
    chat.print("[SkinDeep] Entre dans un monde avant d'utiliser V.")
    return
  end
  if not game.supports("scene") or not scene.available() then
    chat.print("[SkinDeep] Le rendu 3D Zeus n'est pas disponible.")
    return
  end
  if not active then
    beginMorphIn()
    chat.print("[SkinDeep] Transformation en cours.")
  elseif phase == "MORPH_OUT" then
    phase = "SWARM"
    phaseTime = 0
    chat.print("[SkinDeep] Transformation maintenue.")
  else
    phase = "MORPH_OUT"
    phaseTime = 0
    chat.print("[SkinDeep] Retour à la forme humaine.")
  end
end

local function launch(v, time)
  v.activation = -1
  local speed = 0.6 + 1.8 * v.r1
  v.vx = v.nx * speed
  v.vy = v.ny * speed + 0.4 * v.r2
  v.vz = v.nz * speed
  v.cohesion = 0
  v.holdUntil = time + 0.08 + 0.3 * v.r3
end

local function updateVoxel(v, index, dt, time, moveX, moveY, moveZ, wake, airborne, morphOut, px, py, pz, sy, cy)
  local tx, ty, tz = worldPoint(v.x, v.y, v.z, px, py, pz, sy, cy)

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
    pinGoal = smooth((phaseTime - v.y * 0.45 - v.r0 * 0.1) / 0.4)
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
  local inherit = 0.4 + 0.6 * c
  inherit = inherit * (1 - 0) -- no special flight or water blend in this first port
  v.px = v.px - moveX * (1 - inherit)
  v.py = v.py - moveY * (1 - inherit)
  v.pz = v.pz - moveZ * (1 - inherit)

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
end

local function update(dt)
  if not active or not player.exists() then return end
  dt = clamp(dt or 0.05, 0, 0.1)
  if dt <= 0 then return end
  local px, py, pz = player.pos()
  local yaw = math.rad(player.yaw())
  local sy, cy = math.sin(yaw), math.cos(yaw)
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
  clock = clock + dt
  phaseTime = phaseTime + dt

  for i = 1, math.min(#nodes, #voxels) do
    local v = voxels[i]
    updateVoxel(v, i, dt, clock, moveX, moveY, moveZ, wake, airborne, phase == "MORPH_OUT", px, py, pz, sy, cy)
    local node = nodes[i]
    if node and node:exists() then
      node:set({x = v.px, y = v.py, z = v.pz, scale = v.size})
    end
  end
  lastX, lastY, lastZ = px, py, pz

  if phase == "MORPH_IN" and phaseTime >= 0.9 then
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
  id = "skindeep.toggle",
  label = "SkinDeep : transformation",
  default = "v",
  description = "Activer ou désactiver la transformation SkinDeep",
  onPress = requestToggle
})

events.on("tick", function()
  update(1 / 20)
end)

events.on("frame", function(dt)
  -- The game tick remains the authoritative simulation step.
end)

events.on("world_leave", function()
  clearNodes()
  active = false
  phase = "HUMAN"
  phaseTime = 0
  lastX, lastY, lastZ = nil, nil, nil
end)

events.on("unload", function()
  clearNodes()
  if player.exists() then player.setVisible(true) end
end)

mod.log("SkinDeep Lua port prototype loaded: full 1,366-voxel body. Press V in a world.")
