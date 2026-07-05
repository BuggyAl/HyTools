# HyTools
HyTools is a collection of building tools missing from the base game in Hytale.
## Features
### HyTools Selector Axe
Left and right click to make a selection. Integrates with Hytale's built-in Builder Tool functionality allowing for undo and redo keybinds.
### Shape Commands
- /cyl <pattern> [--r=?] [--clear] [--height=1] [--rx=?] [--rz=?]
- /hcyl <pattern> [--r=?] [--clear] [--height=1] [--rx=?] [--rz=?]
- /sphere <pattern> [--r=?] [--clear] [--rx=?] [--ry=?] [--rz=?]
- /hsphere <pattern> [--r=?] [--clear] [--rx=?] [--ry=?] [--rz=?]

#### Notes
- As of v1.0.0, HyTools **does not** have an undo feature for shape commmands
- Adding the "--clear" flag will override any pattern and delete blocks within the defined shape
- You must provide EITHER --r or --rx/--ry/--rz
- The pattern field uses Hytale's built-in pattern argument type (ex. 20%Rock_Stone,80%Rock_Shale)
## License
HyTools is licensed under GPLv3 as it incorporates work from [EngineHub/WorldEdit](https://github.com/EngineHub/WorldEdit). You can find a copy of the license under [LICENSE.txt](https://github.com/BuggyAl/HyTools/blob/master/LICENSE.txt).
