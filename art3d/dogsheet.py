from PIL import Image
S=Image.new('RGB',(1950,1160),'#e9b877'); P=Image.open('out/food/plate.png').convert('RGBA')
for k,a in enumerate([f'hotdog_{i}' for i in range(8)]+['hotdog_s0','hotdog_s1']):
    i=Image.open(f'out/food/{a}.png').convert('RGBA').resize((390,390)); x,y=k%5*390,k//5*390
    S.paste(i,(x,y),i)
i=Image.open('out/food/hotdog_7.png').convert('RGBA')
for k,m in enumerate((1,3,4,7)):
    i=Image.open(f'out/food/hotdog_{m}.png').convert('RGBA'); S.paste(P,(k*300,840),P); q=i.resize((234,234)); S.paste(q,(k*300+13,820+int(110-20)-150+int(0)+0+20),q)
    t=i.resize((78,78)); S.paste(t,(1300+k*100,900),t)
S.save('out/hd.png')
