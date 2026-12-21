print("Testing 123...")
local writer = files.getWriter("/output.txt")
local text = "Hello World!"

for i = 1, #text do
    writer(text:byte(i))
end
writer(-1)
while true do coroutine.yield() end