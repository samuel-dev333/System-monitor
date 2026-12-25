package.path = "extensions/lua/?.lua;" .. package.path

local extension = require("system_monitor")
assert(extension.id == "system-monitor.summary")
assert(extension.api_version == 1)

local summary = extension.render({
    cpu_percent = 25.5,
    memory_used_mb = 512,
    memory_total_mb = 1024,
})
assert(summary == "CPU 25.5% | RAM 512 / 1024 MB")

local unavailable = extension.render({
    memory_used_mb = 0,
    memory_total_mb = 0,
})
assert(unavailable == "CPU unavailable | RAM 0 / 0 MB")

local ok = pcall(function()
    extension.render({ memory_used_mb = 10, memory_total_mb = 5 })
end)
assert(not ok, "invalid memory bounds must be rejected")
print("Lua 5.4 extension tests passed.")
