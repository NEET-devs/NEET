assert(computer, "Computer API missing")
assert(files, "Files API missing")
assert(load, "Load function missing")

local bootPath = computer.getBootPath()
if not files.isFile(bootPath) then
    computer.crash("Cant find boot file \""..bootPath.."\" for computer "..computer.getMachineUUID():sub(0,6))
    coroutine.yield()
end
local reader = files.getReader(bootPath)
local entrypoint = load(function ()
    local byte = reader()
    if byte==-1 then return "" end
    return string.char(byte)
end , computer.getMachineUUID():sub(0,6))
entrypoint()