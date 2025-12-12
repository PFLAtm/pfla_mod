# Client side mod with small additions for 1.12.2

## Features 
- send a message in chat when Inventory is full
- connect to YouTube live chat and forward messages to ingame chat (for more info see below)
- option for custom authstring parameter to use with selfhosted Yggdrasil Session Server (Thanks to RobiTobi <3)

### Youtube chat integration
- put google api key in pfla_mod.config in liteloader config dir
- put channel id in ingame config field
- use /yt command to toggle functionality
    - /yt shows help and status information
    - /yt on/off starts/stops the message poller
    - /yt show toggles visibility of messages

### Selfhosted Yggdrasil integration
- set up your own Yggdrasil Server [instructions](github.com/Robitobi01/SelfhostedYggdrasil/blob/master/README.md)
- put the authstring in the text box 
- enable it using the check mark
- Mixin to inject authstring is 99% borrowed from [cuteless mod](https://github.com/Nessiesson/CutelessMod)
