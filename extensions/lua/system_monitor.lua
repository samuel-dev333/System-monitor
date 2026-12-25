-- Lua 5.4 extension contract for optional System Monitor metric presentation.
-- The host supplies a plain Lua table; this module never reads files or executes commands.
local extension = {
    id = "system-monitor.summary",
    api_version = 1,
    name = "System Monitor Summary",
}

local function finite_nonnegative(value)
    return type(value) == "number"
        and value == value
        and value >= 0
        and value < math.huge
end

function extension.render(snapshot)
    assert(type(snapshot) == "table", "snapshot must be a table")
    assert(finite_nonnegative(snapshot.memory_total_mb), "memory_total_mb must be nonnegative")
    assert(finite_nonnegative(snapshot.memory_used_mb), "memory_used_mb must be nonnegative")
    assert(snapshot.memory_used_mb <= snapshot.memory_total_mb, "used memory exceeds total memory")

    local cpu = "unavailable"
    if finite_nonnegative(snapshot.cpu_percent) and snapshot.cpu_percent <= 100 then
        cpu = string.format("%.1f%%", snapshot.cpu_percent)
    end

    return string.format(
        "CPU %s | RAM %.0f / %.0f MB",
        cpu,
        snapshot.memory_used_mb,
        snapshot.memory_total_mb
    )
end

return extension
