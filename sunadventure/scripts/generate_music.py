import math, random, wave, struct, os
SR=22050
DUR=115
random.seed(42)
out=os.path.join(os.path.dirname(__file__),'..','build','generated','sunassets','music')
os.makedirs(out,exist_ok=True)
tracks=[
 ('imperial_ambience.wav',[(130.81,164.81,196.00),(110.00,146.83,174.61),(98.00,123.47,146.83),(116.54,146.83,174.61)], [261.63,329.63,392.00,493.88,392.00,329.63],0),
 ('old_hall_wind.wav',[(65.41,98.00,130.81),(73.42,110.00,146.83),(58.27,87.31,116.54),(69.30,103.83,138.59)],[196.00,233.08,174.61,207.65,155.56,196.00],1),
 ('midnight_pursuit.wav',[(55.00,82.41,110.00),(61.74,92.50,123.47),(51.91,77.78,103.83),(58.27,87.31,116.54)],[110.00,146.83,164.81,123.47,98.00,155.56],2),
 ('basement_heartbeat.wav',[(43.65,65.41,87.31),(49.00,73.42,98.00),(41.20,61.74,82.41),(46.25,69.30,92.50)],[87.31,98.00,110.00,82.41,73.42,98.00],3)
]
for name,chords,notes,mode in tracks:
 path=os.path.join(out,name)
 with wave.open(path,'wb') as w:
  w.setnchannels(2); w.setsampwidth(2); w.setframerate(SR)
  batch=bytearray()
  for n in range(SR*DUR):
   t=n/SR; ci=int(t/28.75)%4; fade=min(1,t/3,(DUR-t)/3)
   pad=sum((math.sin(2*math.pi*freq*t)+.28*math.sin(2*math.pi*freq*2.003*t))/3 for freq in chords[ci])
   beat=t%(2.5 if mode<2 else 1.25); f=notes[int(t/(.625 if mode<2 else .3125))%len(notes)]
   env=math.exp(-beat*(2.5+mode*.8))
   pluck=math.sin(2*math.pi*f*t)*env
   bell=(math.sin(2*math.pi*f*2.01*t)+.35*math.sin(2*math.pi*f*3.97*t))*math.exp(-beat*5)
   wind=(math.sin(2*math.pi*(.13+mode*.025)*t)+.5*math.sin(2*math.pi*.09*t))*(.04+mode*.018)
   pulse=math.sin(2*math.pi*(1.0+mode*.22)*t)*(.012+mode*.012)*(.5+.5*math.sin(2*math.pi*.08*t))
   left=(pad*(.10-mode*.012)+pluck*.07+bell*.025+wind+pulse)*fade
   right=(pad*(.10-mode*.012)+math.sin(2*math.pi*f*1.004*t)*env*.07+bell*.025-wind+pulse)*fade
   batch.extend(struct.pack('<hh',int(max(-.9,min(.9,left))*32767),int(max(-.9,min(.9,right))*32767)))
   if len(batch)>=262144: w.writeframesraw(batch); batch.clear()
  if batch: w.writeframesraw(batch)
 print(path,os.path.getsize(path))
