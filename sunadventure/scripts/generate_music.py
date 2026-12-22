import math, random, wave, struct, os
SR=22050
DUR=100
random.seed(42)
out=os.path.join(os.path.dirname(__file__),'..','build','generated','sunassets','music')
os.makedirs(out,exist_ok=True)
path=os.path.join(out,'imperial_ambience.wav')
# Original instrumental loop: layered pads, plucked arpeggios, soft bell tones and wind.
chords=[(130.81,164.81,196.00),(110.00,146.83,174.61),(98.00,123.47,146.83),(116.54,146.83,174.61)]
notes=[261.63,329.63,392.00,493.88,392.00,329.63,293.66,349.23,440.00,523.25,440.00,349.23]
frames=[]
for n in range(SR*DUR):
 t=n/SR
 ci=int(t/25)%len(chords)
 fade=min(1,t/3,(DUR-t)/3)
 pad=0.0
 for k,f in enumerate(chords[ci]):
  pad += (math.sin(2*math.pi*f*t)+0.35*math.sin(2*math.pi*f*2.003*t))/3
 beat=t%2.5
 idx=int(t/0.625)%len(notes)
 f=notes[idx]
 env=math.exp(-beat*2.8)
 pluck=math.sin(2*math.pi*f*t)*env
 bellenv=math.exp(-beat*5.5)
 bell=(math.sin(2*math.pi*f*2.01*t)+0.4*math.sin(2*math.pi*f*3.97*t))*bellenv
 wind=(math.sin(2*math.pi*0.17*t)+0.5*math.sin(2*math.pi*0.11*t))*0.025
 left=(pad*0.105+pluck*0.075+bell*0.028+wind)*fade
 right=(pad*0.105+math.sin(2*math.pi*f*1.003*t)*env*0.075+bell*0.028-wind)*fade
 # Subtle deterministic dither prevents an overly synthetic silent floor.
 left=max(-0.95,min(0.95,left)); right=max(-0.95,min(0.95,right))
 frames.append(struct.pack('<hh',int(left*32767),int(right*32767)))
with wave.open(path,'wb') as w:
 w.setnchannels(2); w.setsampwidth(2); w.setframerate(SR); w.writeframes(b''.join(frames))
print(path,os.path.getsize(path))
