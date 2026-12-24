"""生成演示数据。可选工具，直接导入 grade_system.sql 无需 Python。"""
from pathlib import Path
import random
import bcrypt

random.seed(42)
folder = Path(__file__).parent
rows = {}
def add(table, *args):
    rows.setdefault(table, []).append('(' + ','.join('NULL' if v is None else repr(v) for v in args) + ')')

def account(uid, code, role):
    pwd = bcrypt.hashpw(b'123456', bcrypt.gensalt(rounds=10)).decode()
    add('sys_user', uid, code, pwd, role)

account(1, 'admin', 'admin')
for i, major in enumerate(['软件工程','计算机科学与技术','人工智能'],1):
    add('major',i,major)
    for j in [1,2]:
        add('school_class',2*i+j-2,['软工','计科','人工智能'][i-1]+'240'+str(j),i,2024)

courses = ['Java Web应用','数据库原理','计算机网络','操作系统','软件工程','Java程序设计',
           '数据结构','大学英语','高等数学','离散数学','Python程序设计','计算机组成原理']
for i, name in enumerate('周明远 陈静 李文博 吴海燕 张晨 刘思远 胡丹 郑志鹏 林清 赵欣 孙建华 徐静怡'.split(),1):
    account(i+1, f'T{i:03}', 'teacher')
    add('teacher',i,i+1,name,['讲师','副教授','教授'][i%3])
    add('course',i,f'C{i:03}',courses[i-1],[3,4,2][i%3])

names = [a+b for a in '陈周王林赵刘张徐胡杨孙马许吴李郭黄何郑朱' for b in '思雨 子涵 文涛 佳宁 志远 宇航 明轩 雨桐 欣怡 博文 晓彤 景辰'.split()]
random.shuffle(names)
for i in range(1,181):
    account(13+i,str(202401000+i),'student')
    add('student',i,13+i,names[i-1],random.choice(['男','女']),(i-1)//30+1)

# 先生成两个学期所有开课记录。第 51 号为软工2401的 Java Web 演示课。
tasks=[]
for term in [0,1]:
    for k in range(5):
        for cls in range(1,7):
            course = ([6,7,8,9,10] if term==0 else [2,3,4,5,1])[k]
            if cls>=5 and course in (5,10):
                course = 11 if course==5 else 12
            tasks.append(('2025-2026-2' if term==0 else '2026-2027-1',cls,course,course))
tasks[50],tasks[54]=tasks[54],tasks[50]
for t,(term,cls,teacher,course) in enumerate(tasks,1):
    add('teaching_task',t,term,cls,teacher,course,int(t<=50))
    for j in range(1,31):
        s=(cls-1)*30+j
        base=random.gauss(77,11)
        a,b=[max(25,min(100,round(base+random.gauss(d,6)))) for d in (4,-2)]
        if t==1 and j==2: b=0
        if t>56: a=b=None
        add('grade',(t-1)*30+j,t,s,a,b)
sql = (folder/'schema.sql').read_text(encoding='utf8')+'\nSTART TRANSACTION;\n'
for table in ['sys_user','major','school_class','student','teacher','course','teaching_task','grade']:
    sql += f'INSERT INTO {table} VALUES\n'+',\n'.join(r[:-1]+',DEFAULT)' if table=='grade' else r for r in rows[table])+';\n'
(folder/'grade_system.sql').write_text(sql+'COMMIT;\n',encoding='utf8')
