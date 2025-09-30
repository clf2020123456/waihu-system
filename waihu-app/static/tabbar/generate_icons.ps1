# Generate TabBar Icons PowerShell Script
Add-Type -AssemblyName System.Drawing

# Define colors
$normalColor = [System.Drawing.Color]::FromArgb(122, 126, 131)  # #7A7E83
$activeColor = [System.Drawing.Color]::FromArgb(60, 197, 31)    # #3cc51f

# Function to create icons
function Create-Icon {
    param(
        [string]$filename,
        [System.Drawing.Color]$color,
        [string]$iconType
    )
    
    $bitmap = New-Object System.Drawing.Bitmap(40, 40)
    $graphics = [System.Drawing.Graphics]::FromImage($bitmap)
    $graphics.Clear([System.Drawing.Color]::Transparent)
    
    $pen = New-Object System.Drawing.Pen($color, 3)
    $brush = New-Object System.Drawing.SolidBrush($color)
    
    switch ($iconType) {
        "home" {
            # Draw house icon
            $graphics.DrawRectangle($pen, 8, 12, 24, 20)
            $graphics.DrawLine($pen, 20, 8, 20, 20)
            $graphics.DrawLine($pen, 12, 20, 28, 20)
            $graphics.DrawLine($pen, 16, 24, 16, 28)
            $graphics.DrawLine($pen, 24, 24, 24, 28)
        }
        "sms" {
            # Draw message icon
            $graphics.DrawRectangle($pen, 6, 8, 28, 20)
            $graphics.DrawLine($pen, 6, 8, 20, 16)
            $graphics.DrawLine($pen, 20, 16, 34, 8)
        }
        "call" {
            # Draw phone icon
            $graphics.DrawArc($pen, 8, 8, 24, 24, 0, 180)
            $graphics.DrawLine($pen, 20, 20, 20, 28)
            $graphics.DrawLine($pen, 16, 28, 24, 28)
        }
        "profile" {
            # Draw user icon
            $graphics.DrawEllipse($pen, 16, 8, 8, 8)
            $graphics.DrawArc($pen, 8, 16, 24, 16, 0, 180)
        }
        "crm" {
            # Draw briefcase icon
            $graphics.DrawRectangle($pen, 8, 12, 24, 16)
            $graphics.DrawLine($pen, 12, 8, 28, 8)
            $graphics.DrawLine($pen, 12, 8, 12, 12)
            $graphics.DrawLine($pen, 28, 8, 28, 12)
            $graphics.DrawLine($pen, 16, 28, 24, 28)
        }
        "sms-history" {
            # Draw mail icon
            $graphics.DrawRectangle($pen, 6, 8, 28, 20)
            $graphics.DrawLine($pen, 6, 8, 20, 16)
            $graphics.DrawLine($pen, 20, 16, 34, 8)
            $graphics.DrawLine($pen, 6, 8, 34, 8)
        }
    }
    
    $bitmap.Save($filename, [System.Drawing.Imaging.ImageFormat]::Png)
    $graphics.Dispose()
    $bitmap.Dispose()
    $pen.Dispose()
    $brush.Dispose()
}

# Generate all icons
Write-Host "Generating TabBar icons..."

# Home icons
Create-Icon "home.png" $normalColor "home"
Create-Icon "home-active.png" $activeColor "home"

# SMS icons
Create-Icon "sms.png" $normalColor "sms"
Create-Icon "sms-active.png" $activeColor "sms"

# Call icons
Create-Icon "call.png" $normalColor "call"
Create-Icon "call-active.png" $activeColor "call"

# Profile icons
Create-Icon "profile.png" $normalColor "profile"
Create-Icon "profile-active.png" $activeColor "profile"

# CRM icons
Create-Icon "crm.png" $normalColor "crm"
Create-Icon "crm-active.png" $activeColor "crm"

# SMS History icons
Create-Icon "sms-history.png" $normalColor "sms-history"
Create-Icon "sms-history-active.png" $activeColor "sms-history"

Write-Host "Icon generation completed!"