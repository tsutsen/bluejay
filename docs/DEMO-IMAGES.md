# Demo-mode artwork

Bluejay's demo mode (Settings → About) uses 18 bundled images under
`core/ui/src/main/res/drawable-nodpi/demo_*.jpg`. They are only reference
artwork for the simulated catalog; nothing is fetched from the network.

The original six images shipped with the fork. The additional twelve are
public-domain paintings downloaded from Wikimedia Commons, center-cropped to
16:9 and re-encoded (1280×720 JPEG) for the app.

| Image | Work | Artist | Commons file |
| --- | --- | --- | --- |
| `demo_7.jpg` | The Great Wave off Kanagawa | Katsushika Hokusai | [File:The Great Wave off Kanagawa.jpg](https://commons.wikimedia.org/wiki/File:The_Great_Wave_off_Kanagawa.jpg) |
| `demo_8.jpg` | Mona Lisa | Leonardo da Vinci | [File:Mona Lisa, by Leonardo da Vinci, from C2RMF retouched.jpg](https://commons.wikimedia.org/wiki/File:Mona_Lisa,_by_Leonardo_da_Vinci,_from_C2RMF_retouched.jpg) |
| `demo_9.jpg` | Girl with a Pearl Earring | Johannes Vermeer | [File:Girl with a Pearl Earring.jpg](https://commons.wikimedia.org/wiki/File:Girl_with_a_Pearl_Earring.jpg) |
| `demo_10.jpg` | The Starry Night | Vincent van Gogh | [File:VanGogh-starry night ballance1.jpg](https://commons.wikimedia.org/wiki/File:VanGogh-starry_night_ballance1.jpg) |
| `demo_11.jpg` | The Hay Wain | John Constable | [File:John Constable - The Hay Wain (1821).jpg](https://commons.wikimedia.org/wiki/File:John_Constable_-_The_Hay_Wain_(1821).jpg) |
| `demo_12.jpg` | Wanderer above the Sea of Fog | Caspar David Friedrich | [File:Caspar David Friedrich - Wanderer above the sea of fog.jpg](https://commons.wikimedia.org/wiki/File:Caspar_David_Friedrich_-_Wanderer_above_the_sea_of_fog.jpg) |
| `demo_13.jpg` | The Kiss | Gustav Klimt | [File:The Kiss - Gustav Klimt - Google Cultural Institute.jpg](https://commons.wikimedia.org/wiki/File:The_Kiss_-_Gustav_Klimt_-_Google_Cultural_Institute.jpg) |
| `demo_14.jpg` | A Sunday on La Grande Jatte | Georges Seurat | [File:Georges Seurat - A Sunday on La Grande Jatte -- 1884 - Google Art Project.jpg](https://commons.wikimedia.org/wiki/File:Georges_Seurat_-_A_Sunday_on_La_Grande_Jatte_--_1884_-_Google_Art_Project.jpg) |
| `demo_15.jpg` | The Scream | Edvard Munch | [File:Edvard Munch - The Scream - Google Art Project.jpg](https://commons.wikimedia.org/wiki/File:Edvard_Munch_-_The_Scream_-_Google_Art_Project.jpg) |
| `demo_16.jpg` | Whistler's Mother | James McNeill Whistler | [File:Whistlers Mother high res.jpg](https://commons.wikimedia.org/wiki/File:Whistlers_Mother_high_res.jpg) |
| `demo_17.jpg` | The Birth of Venus | Sandro Botticelli | [File:Sandro Botticelli - La nascita di Venere - Google Art Project - edited.jpg](https://commons.wikimedia.org/wiki/File:Sandro_Botticelli_-_La_nascita_di_Venere_-_Google_Art_Project_-_edited.jpg) |
| `demo_18.jpg` | Impression, Sunrise | Claude Monet | [File:Claude Monet, Impression, soleil levant.jpg](https://commons.wikimedia.org/wiki/File:Claude_Monet,_Impression,_soleil_levant.jpg) |

All listed works are in the public domain (PD-old / PD-Art). Keep this table
in sync when adding or replacing demo artwork, and update the title list in
`DemoPlayback.TITLES`.
