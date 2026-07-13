<template>
  <div class="login-wrap">
    <div class="continer">
      <div class="continer-left">
        <div class="ms-logo"></div>
      </div>
      <div class="ms-logo"></div>
      <div class="ms-login">
        <div class="login-frame">
          <div class="logo">
            <LogoTitle title="?????" />
          </div>
          <m-form :formData="ruleForm" :columns="formColumns" ref="ruleForm" size="medium">
            <div slot="code" class="login-img">
              <el-input :maxlength="4" class="img-input" v-model="ruleForm.code" placeholder="??????" prefix-icon="iconfont iconxingzhuang2x1" :offset="1" @keyup.enter.native="submitForm"></el-input>
              <img @click="getNewLoginImg" :src="showloginImg" alt="???" />
            </div>
          </m-form>
          <el-button slot="btn" class="login-btn" size="medium" type="danger" @click="submitForm">?<span style="margin-left:10px;">?</span></el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script lang="tsx">
import { Component, Vue } from 'vue-property-decorator'
import LogoTitle from '@/components/layout/LogoTitle.vue'
import { randomWord } from '@/utils/formValidate'

@Component({
  components: {
    LogoTitle
  }
})
export default class Login extends Vue {
  private showloginImg = ''
  private ruleForm = {
    account: '13800000000',
    // password: 'admin',
    password: '123456',
    code: '',
    loginType: 2,
    clientToken: ''
  }

  private getTimeCoken = new Date().getTime() * Math.random() * 10000
  $refs!: {
    ruleForm: HTMLFormElement;
  }

  get formColumns () {
    return [
      {
        prop: 'account',
        el: 'input',
        labelWidth: '2px',
        span: 22,
        offset: 1,
        placeholder: '?????',
        prefixIcon: 'iconfont iconshouji2x',
        rules: {
          required: true,
          trigger: 'blur',
          validator: (rule: unknown, value: string, callback: Function) => {
            if (value === '' || value === null) {
              callback(new Error('??????'))
            } else {
              callback()
              // const reg = /^[1][3,4,5,7,8][0-9]{9}$/
              // if (!reg.test(value)) {
              //   callback(new Error('??????????))
              // } else {
              //   callback()
              // }
            }
          }
        }
      },
      {
        prop: 'password',
        el: 'input',
        type: 'password',
        labelWidth: '2px',
        span: 22,
        offset: 1,
        placeholder: '?????',
        prefixIcon: 'iconfont iconmima2x',
        showPassword: true,
        rules: {
          required: true,
          message: '?????',
          trigger: 'blur'
        }
      },
      {
        prop: 'code',
        labelWidth: '2px',
        span: 22,
        offset: 1,
        prefixIcon: 'iconfont iconxingzhuang2x1',
        placeholder: '??????',
        rules: {
          required: true,
          message: '??????',
          trigger: 'blur'
        }
      }
    ]
  }

  created () {
    this.getImageCode()
  }

  getNewLoginImg () {
    this.getImageCode()
  }

  getImageCode () {
    this.ruleForm.clientToken = randomWord(false, 32, 32)
    this.showloginImg = `${process.env.VUE_APP_BACK_API}/user-service/user/imageCode/${this.ruleForm.clientToken}`
  }

  submitForm () {
    this.$refs.ruleForm.validate().then(() => {
      this.ruleForm = {
        ...this.ruleForm,
        clientToken: String(this.ruleForm.clientToken)
      }
      this.$store.dispatch('login', this.ruleForm)
    })
  }
}
</script>

<style lang="scss" scoped>
  .login-wrap {
    overflow: hidden;
    position: relative;
    width: 100%;
    height: 100%;
    display: flex;
    background: url(~@/assets/Login/login-background.png);
    background-size: cover;
    justify-content: center;
    align-items: center;
    .continer {
      width: 1600px;
      height: 773px;
      border-radius: 2px;
      z-index: 1;
      display: flex;
      box-shadow: 0px 2px 82px 0px rgba(25,30,65,1);
      .continer-left {
        width: 890px;
        height: 773px;
        background-color: #fff;
        display: flex;
        justify-content: center;
        align-items: center;
        .ms-logo {
          width: 662px;
          height: 596px;
          background: url(~@/assets/Login/login-center.png);
          background-size: cover;
          justify-content: center;
        }
      }
      .ms-login {
        border-radius: 2px;
        flex: 1;
        display: flex;
        justify-content: center;
        align-items: center;
        background-image: linear-gradient(rgba(73,84,150,1), rgba(46,53,100,1), rgba(25,30,65,1));
        .login-frame {
          text-align: center;
          width: 450px;
          height: 384px;
          .logo {
            padding-top: 18px;
            padding-bottom: 37px;
          }
          .login-img {
            width: 100%;
            display: flex;
            .img-input {
              flex: 1;
              margin-right: 10px;
            }
            img {
              cursor: pointer;
              width: 95px;
              // height:48px;
              // border: 1px solid #727cad;
            }
          }
          .login-btn {
            margin-top: 10px;
          }
        }
      }
    }

    // ??el-input
    ::v-deep .el-input--medium .el-input__inner {
			height: 50px;
			line-height: 50px;
		}

    // ??el-input????
    ::v-deep .el-input__inner {
      border-radius: 0px;
    }

    // ??el-input?placeholder??
    ::v-deep .el-input__inner::placeholder {
      color: #727cad;
      // placeholder???????
      padding-left: 4px;
    }

		::v-deep .el-button {
			width: 91.5%;
			border-radius: 2px;
			padding: 18px 20px;
			box-sizing: border-box;
			font-size: 18px;
			background: linear-gradient(145deg,#ff9090 8%, #ff5757 88%);
		}

		::v-deep .el-input--medium .el-input__icon {
			line-height: 50px;
		}

    ::v-deep .el-input__inner {
      background: #2c3260;
      border: 1px solid #727cad;
    }

    // ??el-input??????
    ::v-deep.el-input__icon {
      font-size: 20px !important;
    }
  }
</style>