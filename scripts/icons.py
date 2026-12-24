from PIL import Image,ImageDraw
from pathlib import Path
p=Path('extension')
for n in [16,48,128,192]:
 im=Image.new('RGBA',(1024,1024))
 d=ImageDraw.Draw(im)
 d.rounded_rectangle((0,0,1023,1023),radius=270,fill='#114c47')
 d.ellipse((259,209,765,715),fill='#ffb16c')
 d.rectangle((140,505,890,810),fill='#114c47')
 d.rounded_rectangle((147,502,877,573),radius=35,fill='#fff4d7')
 d.rounded_rectangle((248,634,776,697),radius=31,fill='#a0d7bf')
 d.rounded_rectangle((366,755,658,811),radius=28,fill='#a0d7bf')
 dest=Path('android/res/drawable-nodpi/icon.png') if n==192 else p/f'{n}.png'
 dest.parent.mkdir(parents=True,exist_ok=True)
 im.resize((n,n),Image.Resampling.LANCZOS).save(dest)
