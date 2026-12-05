-- Blade Ball: Auto Parry + Manual Spam + GUI (Rewrite)
local Players = game:GetService("Players")
local ReplicatedStorage = game:GetService("ReplicatedStorage")
local UserInputService = game:GetService("UserInputService")
local VirtualInputManager = game:GetService("VirtualInputManager")

local Player = Players.LocalPlayer
local Balls = workspace:WaitForChild("Balls")

-- Конфигурация
local Config = {
    AutoParryEnabled = true,
    ParryThreshold = 10,
    SpamEnabled = true,
    SpamInterval = 0.01,
    SpamKey = Enum.KeyCode.F4,
}

local isSpamming = false
local spamThread = nil
local bindListening = false

-- Функция парирования (через VirtualInputManager для надежности)
local function Parry()
    pcall(function()
        VirtualInputManager:SendMouseButtonEvent(0, 0, 0, true, game, 0)
        VirtualInputManager:SendMouseButtonEvent(0, 0, 0, false, game, 0)
    end)
end

local function StartSpam()
    if isSpamming or not Config.SpamEnabled then return end
    isSpamming = true
    spamThread = task.spawn(function()
        while isSpamming do
            Parry()
            task.wait(Config.SpamInterval)
        end
    end)
end

local function StopSpam()
    isSpamming = false
    if spamThread then task.cancel(spamThread); spamThread = nil end
end

-- Создание GUI
local function CreateGUI()
    local ScreenGui = Instance.new("ScreenGui")
    ScreenGui.Name = "VoidBladeGUI"
    ScreenGui.ResetOnSpawn = false
    ScreenGui.Parent = game:GetService("CoreGui")

    local Main = Instance.new("Frame")
    Main.Size = UDim2.new(0, 260, 0, 330)
    Main.Position = UDim2.new(0, 20, 0, 100)
    Main.BackgroundColor3 = Color3.fromRGB(25, 25, 30)
    Main.BorderSizePixel = 0
    Main.Active = true
    Main.Draggable = true
    Main.Parent = ScreenGui
    Instance.new("UICorner", Main).CornerRadius = UDim.new(0, 8)

    local Title = Instance.new("TextLabel")
    Title.Size = UDim2.new(1, -40, 0, 30)
    Title.Position = UDim2.new(0, 10, 0, 0)
    Title.BackgroundTransparency = 1
    Title.Text = "void | Blade Ball"
    Title.TextColor3 = Color3.fromRGB(255, 255, 255)
    Title.TextXAlignment = Enum.TextXAlignment.Left
    Title.Font = Enum.Font.GothamBold
    Title.TextSize = 14
    Title.Parent = Main

    local Minimize = Instance.new("TextButton")
    Minimize.Size = UDim2.new(0, 30, 0, 30)
    Minimize.Position = UDim2.new(1, -30, 0, 0)
    Minimize.BackgroundTransparency = 1
    Minimize.Text = "—"
    Minimize.TextColor3 = Color3.fromRGB(200, 200, 200)
    Minimize.Font = Enum.Font.GothamBold
    Minimize.TextSize = 16
    Minimize.Parent = Main

    local Content = Instance.new("Frame")
    Content.Size = UDim2.new(1, -20, 1, -40)
    Content.Position = UDim2.new(0, 10, 0, 35)
    Content.BackgroundTransparency = 1
    Content.Parent = Main

    Minimize.MouseButton1Click:Connect(function()
        Content.Visible = not Content.Visible
        Main.Size = Content.Visible and UDim2.new(0, 260, 0, 330) or UDim2.new(0, 260, 0, 40)
    end)

    local function SectionLabel(text, y)
        local L = Instance.new("TextLabel")
        L.Size = UDim2.new(1, 0, 0, 20)
        L.Position = UDim2.new(0, 0, 0, y)
        L.BackgroundTransparency = 1
        L.Text = text
        L.TextColor3 = Color3.fromRGB(120, 200, 255)
        L.TextXAlignment = Enum.TextXAlignment.Left
        L.Font = Enum.Font.GothamBold
        L.TextSize = 12
        L.Parent = Content
    end

    local function Toggle(text, y, initial, callback)
        local Btn = Instance.new("TextButton")
        Btn.Size = UDim2.new(1, 0, 0, 26)
        Btn.Position = UDim2.new(0, 0, 0, y)
        Btn.BackgroundColor3 = initial and Color3.fromRGB(40, 120, 60) or Color3.fromRGB(60, 60, 60)
        Btn.BorderSizePixel = 0
        Btn.Text = text .. ": " .. (initial and "ON" or "OFF")
        Btn.TextColor3 = Color3.fromRGB(255, 255, 255)
        Btn.Font = Enum.Font.Gotham
        Btn.TextSize = 12
        Btn.Parent = Content
        Instance.new("UICorner", Btn).CornerRadius = UDim.new(0, 4)
        local state = initial
        Btn.MouseButton1Click:Connect(function()
            state = not state
            Btn.Text = text .. ": " .. (state and "ON" or "OFF")
            Btn.BackgroundColor3 = state and Color3.fromRGB(40, 120, 60) or Color3.fromRGB(60, 60, 60)
            callback(state)
        end)
    end

    local function Slider(label, y, min, max, initial, decimals, callback)
        local Holder = Instance.new("Frame")
        Holder.Size = UDim2.new(1, 0, 0, 40)
        Holder.Position = UDim2.new(0, 0, 0, y)
        Holder.BackgroundTransparency = 1
        Holder.Parent = Content
        local Lbl = Instance.new("TextLabel")
        Lbl.Size = UDim2.new(1, 0, 0, 16)
        Lbl.BackgroundTransparency = 1
        Lbl.Text = label .. ": " .. tostring(initial)
        Lbl.TextColor3 = Color3.fromRGB(220, 220, 220)
        Lbl.TextXAlignment = Enum.TextXAlignment.Left
        Lbl.Font = Enum.Font.Gotham
        Lbl.TextSize = 12
        Lbl.Parent = Holder
        local Bar = Instance.new("Frame")
        Bar.Size = UDim2.new(1, 0, 0, 6)
        Bar.Position = UDim2.new(0, 0, 0, 26)
        Bar.BackgroundColor3 = Color3.fromRGB(50, 50, 55)
        Bar.BorderSizePixel = 0
        Bar.Parent = Holder
        Instance.new("UICorner", Bar).CornerRadius = UDim.new(0, 3)
        local Fill = Instance.new("Frame")
        Fill.Size = UDim2.new((initial - min) / (max - min), 0, 1, 0)
        Fill.BackgroundColor3 = Color3.fromRGB(120, 200, 255)
        Fill.BorderSizePixel = 0
        Fill.Parent = Bar
        Instance.new("UICorner", Fill).CornerRadius = UDim.new(0, 3)
        local Knob = Instance.new("Frame")
        Knob.Size = UDim2.new(0, 12, 0, 12)
        Knob.Position = UDim2.new((initial - min) / (max - min), -6, 0, -3)
        Knob.BackgroundColor3 = Color3.fromRGB(255, 255, 255)
        Knob.BorderSizePixel = 0
        Knob.Parent = Bar
        Instance.new("UICorner", Knob).CornerRadius = UDim.new(1, 0)
        local dragging = false
        local function update(input)
            local rel = math.clamp((input.Position.X - Bar.AbsolutePosition.X) / Bar.AbsoluteSize.X, 0, 1)
            local val = min + (max - min) * rel
            if decimals then
                local mult = 10 ^ decimals
                val = math.floor(val * mult + 0.5) / mult
            end
            Fill.Size = UDim2.new(rel, 0, 1, 0)
            Knob.Position = UDim2.new(rel, -6, 0, -3)
            Lbl.Text = label .. ": " .. tostring(val)
            callback(val)
        end
        Bar.InputBegan:Connect(function(input)
            if input.UserInputType == Enum.UserInputType.MouseButton1 or input.UserInputType == Enum.UserInputType.Touch then
                dragging = true
                update(input)
            end
        end)
        UserInputService.InputChanged:Connect(function(input)
            if dragging and (input.UserInputType == Enum.UserInputType.MouseMovement or input.UserInputType == Enum.UserInputType.Touch) then
                update(input)
            end
        end)
        UserInputService.InputEnded:Connect(function(input)
            if input.UserInputType == Enum.UserInputType.MouseButton1 or input.UserInputType == Enum.UserInputType.Touch then
                dragging = false
            end
        end)
    end

    SectionLabel("AUTO PARRY", 0)
    Toggle("Auto Parry", 24, Config.AutoParryEnabled, function(s) Config.AutoParryEnabled = s end)
    Slider("Threshold", 56, 1, 30, Config.ParryThreshold, 0, function(v) Config.ParryThreshold = v end)

    SectionLabel("MANUAL SPAM", 110)
    Toggle("Spam", 134, Config.SpamEnabled, function(s)
        Config.SpamEnabled = s
        if not s then StopSpam() end
    end)
    Slider("Interval", 166, 0.005, 0.1, Config.SpamInterval, 3, function(v) Config.SpamInterval = v end)

    local BindBtn = Instance.new("TextButton")
    BindBtn.Size = UDim2.new(1, 0, 0, 26)
    BindBtn.Position = UDim2.new(0, 0, 0, 210)
    BindBtn.BackgroundColor3 = Color3.fromRGB(60, 60, 60)
    BindBtn.BorderSizePixel = 0
    BindBtn.Text = "Bind: " .. Config.SpamKey.Name .. " (нажми чтобы сменить)"
    BindBtn.TextColor3 = Color3.fromRGB(255, 255, 255)
    BindBtn.Font = Enum.Font.Gotham
    BindBtn.TextSize = 12
    BindBtn.Parent = Content
    Instance.new("UICorner", BindBtn).CornerRadius = UDim.new(0, 4)
    BindBtn.MouseButton1Click:Connect(function()
        bindListening = true
        BindBtn.Text = "Нажми клавишу..."
    end)

    local Status = Instance.new("TextLabel")
    Status.Size = UDim2.new(1, 0, 0, 40)
    Status.Position = UDim2.new(0, 0, 0, 245)
    Status.BackgroundTransparency = 1
    Status.Text = ""
    Status.TextColor3 = Color3.fromRGB(180, 180, 180)
    Status.TextXAlignment = Enum.TextXAlignment.Left
    Status.Font = Enum.Font.Gotham
    Status.TextSize = 11
    Status.Parent = Content

    task.spawn(function()
        while ScreenGui.Parent do
            Status.Text = string.format(
                "AP: %s | Spam: %s\nThr: %d | Int: %.3f | Bind: %s",
                Config.AutoParryEnabled and "ON" or "OFF",
                Config.SpamEnabled and "ON" or "OFF",
                Config.ParryThreshold,
                Config.SpamInterval,
                Config.SpamKey.Name
            )
            task.wait(0.2)
        end
    end)
end

CreateGUI()

-- Обработка ввода (бинды)
UserInputService.InputBegan:Connect(function(input, gameProcessed)
    if bindListening then
        bindListening = false
        Config.SpamKey = input.KeyCode
        return
    end
    if gameProcessed then return end
    if input.KeyCode == Config.SpamKey then
        StartSpam()
    elseif input.KeyCode == Enum.KeyCode.F5 then
        StopSpam()
    end
end)

UserInputService.InputEnded:Connect(function(input)
    if input.KeyCode == Config.SpamKey then
        StopSpam()
    end
end)

-- Основной цикл отслеживания мяча (обновленная логика)
Balls.ChildAdded:Connect(function(Ball)
    -- Ждем, пока мяч полностью инициализируется
    task.wait(0.1)
    
    local OldPosition = Ball.Position
    local OldTick = tick()
    
    Ball:GetPropertyChangedSignal("Position"):Connect(function()
        -- Проверяем, что мяч летит именно на нас
        local target = Ball:GetAttribute("target")
        if Config.AutoParryEnabled and target == Player.Name then
            local Distance = (Ball.Position - workspace.CurrentCamera.Focus.Position).Magnitude
            local Velocity = (OldPosition - Ball.Position).Magnitude
            
            -- Защита от деления на ноль
            if Velocity > 0.1 then
                -- Вычисляем примерное время до долета (Distance / Velocity)
                local timeToImpact = Distance / Velocity
                
                -- Если мяч долетит через N кадров (порог 10 обычно означает ~0.15 сек)
                if timeToImpact <= (Config.ParryThreshold / 60) then
                    Parry()
                end
            end
        end
        
        -- Обновляем старую позицию
        if (tick() - OldTick) >= 1/60 then
            OldTick = tick()
            OldPosition = Ball.Position
        end
    end)
end)
