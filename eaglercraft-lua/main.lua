local enabled = false
local nodes = {}
local voxels = {}
local lastX, lastY, lastZ = nil, nil, nil
local phase = 0
local morph = 0
local count = 0

local function clamp(v, lo, hi)
  return math.max(lo, math.min(hi, v))
end

local function smooth(v)
  v = clamp(v, 0, 1)
  return v * v * (3 - 2 * v)
end

local function addVoxel(x, y, z, color, seed)
  voxels[#voxels + 1] = {
    x = x, y = y, z = z,
    px = x + math.sin(seed * 12.31) * 0.35,
    py = y + math.cos(seed * 8.17) * 0.35,
    pz = z + math.sin(seed * 5.73) * 0.35,
    vx = 0, vy = 0, vz = 0,
    color = color,
    seed = seed,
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
            local c = palette[(seed % #palette) + 1]
            addVoxel(x0 + (x - (w - 1) / 2) * 0.0625,
              y0 + y * 0.0625, z0 + (z - (d - 1) / 2) * 0.0625, c, seed)
          end
        end
      end
    end
  end
  local skin = {0xE7B98F, 0xDDA77D, 0xF0C9A2, 0xC98F68}
  local shirt = {0x4B78C2, 0x3D68B0, 0x5D8BD0, 0x355B9B}
  local pants = {0x34445F, 0x405572, 0x29384F}
  local shoes = {0x292929, 0x414141}
  box(-0.25, 1.50, 0, 8, 8, 8, skin)
  box(-0.25, 0.75, 0, 8, 12, 4, shirt)
  box(-0.375, 0.76, 0, 4, 12, 4, skin)
  box(0.375, 0.76, 0, 4, 12, 4, skin)
  box(-0.125, 0.00, 0, 4, 12, 4, pants)
  box(0.125, 0.00, 0, 4, 12, 4, pants)
  box(-0.125, -0.02, 0, 4, 2, 5, shoes)
  box(0.125, -0.02, 0, 4, 2, 5, shoes)
  count = #voxels
end

local function clearNodes()
  for i = 1, #nodes do
    if nodes[i] and nodes[i]:exists() then nodes[i]:remove() end
  end
  nodes = {}
end

local cubeMesh = nil
local function makeMesh()
  if cubeMesh then return end
  cubeMesh = scene.mesh({{type = "box", size = {1, 1, 1}, color = 0xFFFFFF}})
end

local function spawnNodes()
  clearNodes()
  makeMesh()
  local n = math.min(#voxels, 480)
  for i = 1, n do
    local v = voxels[i]
    local px, py, pz = player.pos()
    local yaw = math.rad(player.yaw())
    local sy, cy = math.sin(yaw), math.cos(yaw)
    local wx = px + v.x * cy - v.z * sy
    local wz = pz + v.x * sy + v.z * cy
    v.px, v.py, v.pz = wx, py + v.y, wz
    nodes[i] = scene.add({
      mesh = cubeMesh,
      at = {wx, py + v.y, wz},
      scale = v.size,
      color = v.color,
      bright = false,
      shadow = 0
    })
  end
end

local function setEnabled(on)
  if enabled == on then return end
  enabled = on
  if enabled then
    if not game.inWorld() or not player.exists() then
      enabled = false
      chat.print("[SkinDeep] Entre dans un monde avant d'activer la transformation.")
      return
    end
    if not game.supports("scene") or not scene.available() then
      enabled = false
      chat.print("[SkinDeep] Le rendu 3D Zeus n'est pas disponible.")
      return
    end
    buildBody()
    spawnNodes()
    player.setVisible(false)
    morph = 0
    chat.print("[SkinDeep] Transformation activée (prototype Lua).")
  else
    clearNodes()
    if player.exists() then player.setVisible(true) end
    morph = 0
    chat.print("[SkinDeep] Transformation désactivée.")
  end
end

local function update(dt)
  if not enabled or not player.exists() then return end
  local x, y, z = player.pos()
  local yaw = math.rad(player.yaw())
  local s, c = math.sin(yaw), math.cos(yaw)
  local vx, vy, vz = player.velocity()
  local speed = math.sqrt(vx * vx + vz * vz)
  local moving = clamp(speed * 2.8, 0, 1)
  local onGround = player.isOnGround()
  phase = phase + dt * (5 + moving * 7)
  morph = clamp(morph + dt * 1.8, 0, 1)
  local blend = smooth(morph)
  for i = 1, #nodes do
    local v = voxels[i]
    local targetX = x + v.x * c - v.z * s
    local targetY = y + v.y + math.sin(phase + v.seed * 0.19) * 0.008 * moving
    local targetZ = z + v.x * s + v.z * c
    local swirl = (1 - blend) * (0.25 + 0.35 * math.sin(phase * 0.7 + v.seed))
    targetX = targetX + math.sin(phase + v.seed * 0.13) * swirl
    targetY = targetY + math.cos(phase * 0.8 + v.seed * 0.11) * swirl
    targetZ = targetZ + math.sin(phase * 0.9 + v.seed * 0.17) * swirl
    local dx, dy, dz = targetX - v.px, targetY - v.py, targetZ - v.pz
    local spring = 34
    local damping = 10
    v.vx = (v.vx + dx * spring * dt) * math.exp(-damping * dt)
    v.vy = (v.vy + dy * spring * dt) * math.exp(-damping * dt)
    v.vz = (v.vz + dz * spring * dt) * math.exp(-damping * dt)
    v.px = v.px + v.vx * dt
    v.py = v.py + v.vy * dt
    v.pz = v.pz + v.vz * dt
    if nodes[i] and nodes[i]:exists() then
      nodes[i]:set({x = v.px, y = v.py, z = v.pz, scale = v.size})
    end
  end
  lastX, lastY, lastZ = x, y, z
end

keys.bind({
  id = "skindeep.toggle",
  label = "SkinDeep : transformation",
  default = "v",
  description = "Activer ou désactiver la transformation SkinDeep",
  onPress = function() setEnabled(not enabled) end
})

events.on("tick", function()
  if not enabled then return end
  update(1 / 20)
end)

events.on("world_leave", function()
  if enabled then
    clearNodes()
    enabled = false
  end
end)

events.on("unload", function()
  clearNodes()
  if player.exists() then player.setVisible(true) end
end)

mod.log("SkinDeep Lua prototype loaded. Press V in a world.")
