from pathlib import Path

ROOT = Path(__file__).parent / 'src'

# SuccessOrFailInfo.vue
path = ROOT / 'components/layout/SuccessOrFailInfo.vue'
text = path.read_text(encoding='utf-8', errors='replace')
for line in text.splitlines():
    if 'timeOut' in line and '<p>' in line:
        text = text.replace(line, '      <p><span>{{ timeOut }}</span>s后自动返回首页</p>')
        break
path.write_text(text, encoding='utf-8')
print('fixed SuccessOrFailInfo.vue')

# HomeTableList.vue
path = ROOT / 'components/home/HomeTableList.vue'
text = path.read_text(encoding='utf-8', errors='replace')
text = text.replace(
    """            <div class=\"item-bottom-right\">
              <div class=\"item\">
                <!-- <div class=\"money\">{{ item.totalBill ? item.totalBill / 100 : 0 }}</div> -->
                <div class=\"money\">{{ Number(item.totalBill) / 100 > 10000 ? (Number(item.totalBill) / 100 / 10000).toFixed(2) : item.totalBill / 100 }}</div>
                <div class=\"right-h2\">""",
    """            <div class=\"item-bottom-right\">
              <div class=\"item\">
                <!-- <div class=\"money\">{{ item.totalBill ? item.totalBill / 100 : 0 }}</div> -->
                <div class=\"money\">{{ Number(item.totalBill) / 100 > 10000 ? (Number(item.totalBill) / 100 / 10000).toFixed(2) : item.totalBill / 100 }}</div>
                <div class=\"right-h2\">"""
)
# Fix broken closing tags in card item
old_block = None
lines = text.splitlines()
for i, line in enumerate(lines):
    if 'item-bottom-right' in line:
        start = i
        for j in range(i, min(i + 10, len(lines))):
            if lines[j].strip() == '<div class="pick"></div>':
                old_block = '\n'.join(lines[start:j+1])
                break
        break

new_block = """            <div class=\"item-bottom-right\">
              <div class=\"item\">
                <!-- <div class=\"money\">{{ item.totalBill ? item.totalBill / 100 : 0 }}</div> -->
                <div class=\"money\">{{ Number(item.totalBill) / 100 > 10000 ? (Number(item.totalBill) / 100 / 10000).toFixed(2) : item.totalBill / 100 }}</div>
                <div class=\"right-h2\">分账金额（{{ Number(item.totalBill) / 100 > 10000 ? '万元' : '元' }}）</div>
              </div>
            </div>
          </div>
        </div>
        <div class=\"pick\"></div>"""

if old_block and old_block in text:
    text = text.replace(old_block, new_block)

for i, line in enumerate(text.splitlines()):
    if 'pageInfo.total' in line and '<p>' in line:
        text = text.replace(line, '        <p>共{{ pageInfo.total }}条记录<span class="total-num"></span> 第{{ pageInfo.current }}/{{ Math.ceil(pageInfo.total / pageInfo.size) }} 页</p>')
    if 'class="prve"' in line:
        text = text.replace(line, '        <el-button class="prve" @click="goPrve" :disabled="pageInfo.current === 1" :class="{ \'disBtn\': pageInfo.current === 1  }">上一页</el-button>')
    if 'class="next"' in line and 'goNext' in line:
        text = text.replace(line, '        <el-button class="next" @click="goNext" :disabled="pageInfo.current === Math.ceil(pageInfo.total / pageInfo.size)" :class="{ \'disBtn\': pageInfo.current === Math.ceil(pageInfo.total / pageInfo.size)  }">下一页</el-button>')

path.write_text(text, encoding='utf-8')
print('fixed HomeTableList.vue')

# HomeCard.vue
path = ROOT / 'components/home/HomeCard.vue'
text = path.read_text(encoding='utf-8', errors='replace')
lines = text.splitlines()
for i, line in enumerate(lines):
    if line.strip().startswith('<h2>'):
        lines[i] = '          <h2>今日总收入</h2>'
    if 'class="company"' in line and 'cardInfo.dayMoney' not in line and 'Number' not in line:
        lines[i] = "            <span class=\"company\">{{ Number(cardInfo.dayMoney) / 100 > 10000 ? '万元' : '元' }}</span>"
    elif 'class="company"' in line and '????' in line:
        lines[i] = "            <span class=\"company\">{{ Number(cardInfo.dayMoney) / 100 > 10000 ? '万元' : '元' }}</span>"
path.write_text('\n'.join(lines), encoding='utf-8')
print('fixed HomeCard.vue')
