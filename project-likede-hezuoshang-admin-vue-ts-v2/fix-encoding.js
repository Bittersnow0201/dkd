const fs = require('fs')
const path = require('path')

const root = path.join(__dirname, 'src')

function read (rel) {
  return fs.readFileSync(path.join(root, rel), 'utf8')
}

function write (rel, content) {
  fs.writeFileSync(path.join(root, rel), content, 'utf8')
}

// Login.vue
const loginTemplate = `<template>
  <div class="login-wrap">
    <div class="continer">
      <div class="continer-left">
        <div class="ms-logo"></div>
      </div>
      <div class="ms-logo"></div>
      <div class="ms-login">
        <div class="login-frame">
          <div class="logo">
            <LogoTitle title="合作商后台" />
          </div>
          <m-form :formData="ruleForm" :columns="formColumns" ref="ruleForm" size="medium">
            <div slot="code" class="login-img">
              <el-input :maxlength="4" class="img-input" v-model="ruleForm.code" placeholder="请输入验证码" prefix-icon="iconfont iconxingzhuang2x1" :offset="1" @keyup.enter.native="submitForm"></el-input>
              <img @click="getNewLoginImg" :src="showloginImg" alt="验证码" />
            </div>
          </m-form>
          <el-button slot="btn" class="login-btn" size="medium" type="danger" @click="submitForm">登<span style="margin-left:10px;">录</span></el-button>
        </div>
      </div>
    </div>
  </div>
</template>`

let login = read('pages/Login.vue')
login = login.replace(/<template>[\s\S]*?<\/template>/, loginTemplate)
login = login.replace("placeholder: '?????',", "placeholder: '请输入账号',", 1)
login = login.replace("callback(new Error('??????'))", "callback(new Error('账号不能为空'))")
login = login.replace("placeholder: '?????',", "placeholder: '请输入密码',", 1)
login = login.replace("message: '?????',", "message: '请输入密码',", 1)
login = login.replace("placeholder: '??????',", "placeholder: '请输入验证码',", 1)
login = login.replace("message: '??????',", "message: '请输入验证码',", 1)
write('pages/Login.vue', login)

// HomeTableList.vue
let htl = read('components/home/HomeTableList.vue')
htl = htl.replace(/type !== '[^']*'/g, "type !== '首页'")
htl = htl.replace(/getList\('[^']*'\)/g, "getList('查询')")
htl = htl.replace(/>[\?\uFFFD]{1,6}<\/el-button>/, '>查询</el-button>')
htl = htl.replace(/<div class="left-h2">[^<]*<\/div>/, '<div class="left-h2">订单数（个）</div>')
htl = htl.replace(
  /<div class="right-h2">[\s\S]*?<\/div>/,
  "<div class=\"right-h2\">分账金额（{{ Number(item.totalBill) / 100 > 10000 ? '万元' : '元' }}）</div>"
)
htl = htl.replace(
  /<p>[^<]*<\/p>\s*\n\s*<\/div>\s*\n\s*<\/div>\s*\n\s*<\/div>\s*\n\s*<!-- \?\? -->/,
  "<p>没有找到您要的内容哦~</p>\n        </div>\n      </div>\n    </div>\n\n    <!-- 分页 -->"
)
htl = htl.replace(
  /<p>\?[\s\S]*?<\/p>/,
  '<p>共{{ pageInfo.total }}条记录<span class="total-num"></span> 第{{ pageInfo.current }}/{{ Math.ceil(pageInfo.total / pageInfo.size) }} 页</p>'
)
htl = htl.replace('class="prve" @click="goPrve" :disabled="pageInfo.current === 1" :class="{ \'disBtn\': pageInfo.current === 1  }">???</el-button>', 'class="prve" @click="goPrve" :disabled="pageInfo.current === 1" :class="{ \'disBtn\': pageInfo.current === 1  }">上一页</el-button>')
htl = htl.replace('class="next" @click="goNext" :disabled="pageInfo.current === Math.ceil(pageInfo.total / pageInfo.size)" :class="{ \'disBtn\': pageInfo.current === Math.ceil(pageInfo.total / pageInfo.size)  }">???</el-button>', 'class="next" @click="goNext" :disabled="pageInfo.current === Math.ceil(pageInfo.total / pageInfo.size)" :class="{ \'disBtn\': pageInfo.current === Math.ceil(pageInfo.total / pageInfo.size)  }">下一页</el-button>')
write('components/home/HomeTableList.vue', htl)

// SuccessOrFailInfo.vue
let sfi = read('components/layout/SuccessOrFailInfo.vue')
sfi = sfi.replace(/<p><span>\{\{ timeOut \}\}<\/span>s[^<]*<\/p>/, '<p><span>{{ timeOut }}</span>s后自动返回首页</p>')
sfi = sfi.replace(/infoTitle === '[^']*'/g, (m) => {
  if (m.includes('fail') || m.includes('è´¥') || m.includes('5931')) return "infoTitle === '失败'"
  return "infoTitle === '成功'"
})
sfi = sfi.replace(/alt="[^"]*"/g, (m, offset) => {
  const ctx = sfi.slice(offset, offset + 80)
  if (ctx.includes('fail.png')) return 'alt="失败"'
  if (ctx.includes('success.png')) return 'alt="成功"'
  return m
})
write('components/layout/SuccessOrFailInfo.vue', sfi)

// HomeCard.vue
let hc = read('components/home/HomeCard.vue')
hc = hc.replace(/<h2>[^<]*<\/h2>/, '<h2>今日总收入</h2>')
hc = hc.replace(
  /<span class="company">[^<]*<\/span>/,
  "<span class=\"company\">{{ Number(cardInfo.dayMoney) / 100 > 10000 ? '万元' : '元' }}</span>"
)
hc = hc.replace(/<span class="second-span">[^<]*<\/span>/, '<span class="second-span">同比上周</span>')
write('components/home/HomeCard.vue', hc)

console.log('All files fixed')
