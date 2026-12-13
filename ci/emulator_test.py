#!/usr/bin/env python3
"""Run on a real Android emulator; screenshots are evidence, not generated mockups."""
import pathlib, subprocess, time, re, xml.etree.ElementTree as ET
out=pathlib.Path('screenshots');out.mkdir(exist_ok=True)
def adb(*a):return subprocess.check_output(['adb',*a],text=True).strip()
def screenshot(name):
    with (out/(name+'.png')).open('wb') as f: subprocess.run(['adb','exec-out','screencap','-p'],stdout=f,check=True)
def tap(label, long_press=False):
    for attempt in range(4):
        try:
            adb('shell','uiautomator','dump','/sdcard/valky.xml')
            xml=adb('shell','cat','/sdcard/valky.xml')
            for n in ET.fromstring(xml).iter('node'):
                if label in (n.get('text'),n.get('content-desc')):
                    x1,y1,x2,y2=map(int,re.findall(r'\d+',n.attrib['bounds']))
                    if x2>x1 and y2>y1:
                        x,y=str((x1+x2)//2),str((y1+y2)//2)
                        if long_press: adb('shell','input','swipe',x,y,x,y,'900')
                        else: adb('shell','input','tap',x,y)
                        time.sleep(1.2);return
        except (subprocess.CalledProcessError,ET.ParseError):pass
        time.sleep(.5)
    raise RuntimeError('Could not find control: '+label)
adb('install','-r','app/build/outputs/apk/debug/app-debug.apk')
adb('shell','pm','clear','dev.valky.preview')
adb('shell','am','start','-W','-n','dev.valky.preview/.MainActivity');time.sleep(3)
screenshot('01-clock-editor');tap('Depth');screenshot('02-depth-gallery');tap('Done');screenshot('03-lock-screen');tap('Compact');screenshot('04-compact');tap('AOD');screenshot('05-aod');tap('Lock');tap('Edit');screenshot('06-return-to-editor')
tap('Back',long_press=True);time.sleep(1.2);screenshot('07-performance-overlay');adb('shell','dumpsys','gfxinfo','dev.valky.preview','reset');tap('Done');tap('Compact');tap('AOD');tap('Lock');tap('Edit');(out/'frame-metrics.txt').write_text(adb('shell','dumpsys','gfxinfo','dev.valky.preview'));(out/'memory.txt').write_text(adb('shell','dumpsys','meminfo','dev.valky.preview'));assert adb('shell','pidof','dev.valky.preview'), 'App process not alive'
print('Emulator launch, navigation and screenshot smoke test passed')
