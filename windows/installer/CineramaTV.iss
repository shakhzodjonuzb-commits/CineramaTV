#define MyAppName "Cinerama TV"
#define MyAppVersion "1.0.0"
#define MyAppPublisher "Shakhzodjon Apps"
#define MyAppExeName "CineramaTV.exe"

[Setup]
AppId={{B1D8E3A4-91D7-4E38-A45C-CCB8A6D41A01}
AppName={#MyAppName}
AppVersion={#MyAppVersion}
AppPublisher={#MyAppPublisher}
DefaultDirName={autopf}\Cinerama TV
DefaultGroupName=Cinerama TV
OutputDir=Output
OutputBaseFilename=CineramaTV-Setup
Compression=lzma2
SolidCompression=yes
WizardStyle=modern
ArchitecturesInstallIn64BitMode=x64
UninstallDisplayIcon={app}\{#MyAppExeName}

[Files]
Source: "..\CineramaTV\bin\Release\net8.0-windows\win-x64\publish\*"; DestDir: "{app}"; Flags: recursesubdirs ignoreversion

[Icons]
Name: "{group}\Cinerama TV"; Filename: "{app}\{#MyAppExeName}"
Name: "{autodesktop}\Cinerama TV"; Filename: "{app}\{#MyAppExeName}"; Tasks: desktopicon

[Tasks]
Name: "desktopicon"; Description: "Create a desktop shortcut"; GroupDescription: "Additional icons:"
