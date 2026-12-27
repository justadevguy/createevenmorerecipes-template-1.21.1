"""Approved-direction sample icons for the food art restyle (food-art-plan.md): original 16x16 pixel grids, one (rows, palette)
per id in S, '.' = transparent. Chat 1 moves them into the art kit and deletes this file."""

# shared wooden bowl: K outline, d dark wood, w wood, l light rim
WOOD={'K':'3b2314','d':'6b4022','w':'93602f','l':'c08a4a'}
def bowl(inner):
    return ["................","................","................","................"]+inner+[
    ".KllllllllllllK.",".KwwwwwwwwwwwwK.","..KwwwwwwwwwwK..","..KdwwwwwwwwdK..","...KddddddddK...","....KKKKKKKK...."] 
def pad(r): return [x.ljust(16,'.')[:16] for x in r]+['.'*16]*(16-len(r))
S={}
# beef stew: broth G/g, meat M/m/n, carrot C/c, potato P/p, herb v
S['beef_stew']=(pad(["................","................","................","......KKKK......",
"....KKmmMKKKK...","..KKgmMMMnPPpKK.",".KgCCgnMnnPPpggK",".KllccgvgnnppllK",
".KwllllllllllwwK","..KwwwwwwwwwwK..","..KdwwwwwwwwwK..","..KddwwwwwwwdK..","...KdddddddddK..","....KKKKKKKK...."]),
 dict(WOOD,g='7a3418',M='b4653a',m='d68a50',n='7b3b22',C='f29a2e',c='c4661c',P='f3d585',p='cfa452',v='5f8f2f'))
S['chicken_curry']=(pad(["................","................","................","......KKKK......",
"....KKRRrKKKK...","..KKyYMmmnRRrKK.",".KyYYYMMnnRvRyyK",".KllyYYvYyyrrllK",
".KwllllllllllwwK","..KwwwwwwwwwwK..","..KdwwwwwwwwwK..","..KddwwwwwwwdK..","...KdddddddddK..","....KKKKKKKK...."]),
 dict(WOOD,y='b8660f',Y='e59a1c',M='f4cc80',m='d9a257',n='a86a30',R='fbf7e6',r='d8cfae',v='4f8a2c'))
S['apple_pie']=(pad(["................","................","................",".....KKKKKK.....",
"...KKHHHHHHKK...","..KHHaHhaHhaHK..",".KHaHhaAhaHhahK.",".KHhaHhaHhaAhhK.",
".KHaHhaHhaHhahK.",".KsHHhhhhhhhhsK.","..KsshsshsshsK..","..KSSsssssssSK..","...KKSSSSSSKK...",".....KKKKKK....."]),
 {'K':'4a2a10','H':'f6cf7c','h':'d99a45','s':'b06f2c','S':'824a1c','a':'9c3414','A':'d8701f'})
S['chocolate_cake_slice']=(pad(["................","................","..........KK....",".........KRrK...",
"......KKKKffKK..","...KKKfFFFFffK..",".KKfFFFFFFfffK..",".KffffffffffgK..",
".KccccccccccgK..",".KFFFFFFFFFFgK..",".KccccccccccgK..",".KCCCCCCCCCCgK..",".KKKKKKKKKKKKK.."]),
 {'K':'25110a','F':'8a5030','f':'66361f','g':'3f1e10','c':'b97f4e','C':'8c5a34','R':'e0334a','r':'9c1430'})
S['shish_kebab']=(pad(["................",".............KK.","............KtK.","........KKKKtK..",
".......KmMMnK...",".......KMMnnK...","......KGGgnK....",".....KKGgKK.....",
"....KmMMnK......","....KMMnnK......","...KRRrnK.......","...KRrKK........","..KtKK..........",".KtK............",".KK............."]),
 {'K':'3a1c10','M':'a4512a','m':'d27a3c','n':'6d2c17','G':'7fbf3a','g':'3f7a22','R':'e8452c','r':'9c1f18','t':'d9b074'})
S['sourdough_loaf']=(pad(["................","................","................",".....KKKKKK.....",
"...KKHHHHHHKK...","..KHHcHHHcHHhK..",".KHHccHHccHHhhK.",".KHccHhccHhcchK.",
".KhcHhhcHhhchhK.",".KhhhhhhhhhhhsK.",".KsfhhhhhhhfssK.","..KsssssssssSK..","...KKSSSSSSKK...",".....KKKKKK....."]),
 {'K':'3f220d','H':'e5a852','h':'c27c32','s':'9a5a22','S':'713c14','c':'f8e3ac','f':'ecc57a'})
S['glazed_doughnut']=(pad(["................","................",".....KKKKKK.....","...KKGGGGggKK...",
"..KGWWGGGGgggK..",".KGWGGggggGgggK.",".KGGGgKKKKgGggK.",".KGGggK..KggggK.",
".KdGggdKKdgggdK.",".KddgdDDDDgdddK.",".KDddddddddddDK.","..KDDddddddDDK..","...KKDDDDDDKK...",".....KKKKKK....."]),
 {'K':'4a2a10','G':'fbdd9a','g':'eab55a','W':'fff6d8','d':'c4802f','D':'93561d'})
S['berry_jam']=(pad(["................","....KKKKKKKK....","....KrwrwrwK....","...KwrwrwrwrK...",
"...KKtTTTTtKK...","....KqqqqqqK....","...KqWjjjjjqK...","..KqWJJJJJJjqK..",
"..KqWJppppJjqK..","..KqJJpPPpJjqK..","..KqJJppppJjqK..","..KqjJJJJJjjqK..","...KqjjjjjjqK...","....KKKKKKKK...."]),
 {'K':'2a2330','w':'f4ece0','r':'c8323c','t':'8a5a2c','T':'c9975a','q':'bcd8e4','W':'eef8ff','J':'b01f4e','j':'7a1038','p':'f1ddb0','P':'b01f4e'})
