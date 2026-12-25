-- Minimal argument-only host for the bundled Lua extension.
-- No shell, file-system APIs, network APIs, or arbitrary commands are exposed to the extension.
local extension_path = assert(arg[1], "extension path is required")
local cpu_arg = assert(arg[2], "CPU argument is required")
local used_mb = assert(tonumber(arg[3]), "used memory must be numeric")
local total_mb = assert(tonumber(arg[4]), "total memory must be numeric")
local cpu = cpu_arg == "na" and nil or tonumber(cpu_arg)

local safe_environment = {
    assert = assert,
    error = error,
    math = math,
    string = string,
    tonumber = tonumber,
    tostring = tostring,
    type = type,
}
local chunk, load_error = loadfile(extension_path, "t", safe_environment)
assert(chunk, load_error)
local extension = chunk()
assert(type(extension) == "table" and type(extension.render) == "function",
    "extension must return a table with render(snapshot)")

local result = extension.render({
    cpu_percent = cpu,
    memory_used_mb = used_mb,
    memory_total_mb = total_mb,
})
assert(type(result) == "string", "extension output must be a string")
io.write(result, "\n")
