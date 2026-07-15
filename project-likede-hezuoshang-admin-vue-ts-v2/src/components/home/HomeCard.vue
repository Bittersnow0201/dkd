<template>
  <div class="home-card">
    <!-- ??/??????-->
    <div class="card-top">
      <img class="img-top" src="@/assets/Index/light-red-Shading.png" alt="" />
      <!-- 今日数据 -->
      <div class="income">
        <div class="income-left">
          <h2>今日总收入</h2>
          <p>
            <span class="money">{{ newDayMoney }}</span>
            <span class="company">{{ Number(cardInfo.dayMoney) / 100 > 10000 ? '万元' : '元' }}</span>
          </p>
        </div>
        <div class="income-right">
          <h2>今日订单数</h2>
          <p>
            <span class="money">{{ cardInfo.dayOrderNumber || 0 }}</span>
            <span class="company">单</span>
          </p>
        </div>
      </div>
      <!-- 同比上周 -->
      <div class="percent">
        <h3>
          <img v-if="Number(cardInfo.percent) >= 0" src="@/assets/Index/up.png" alt=""/>
          <img v-else src="@/assets/Index/down.png" alt=""/>
          <span class="percent-span">{{ cardInfo.percent }}%</span>
          <span class="second-span">同比上周</span>
        </h3>
      </div>
      <img class="img-bottom" src="@/assets/Index/blue-Shading.png" alt="" />
    </div>
    <!-- 本周数据 -->
    <div class="card-bottom">
      <img class="img-top" src="@/assets/Index/blue-Shading.png" alt="" />
      <div class="income">
        <div class="income-left">
          <h2>本周总收入</h2>
          <p>
            <span class="money">{{ newWeekMoney }}</span>
            <span class="company">{{ Number(cardInfo.weekMoney) / 100 > 10000 ? '万元' : '元' }}</span>
          </p>
          <p style="margin-top: 4px; margin-left: 40px; font-size: 12px; color: #fff;">
            <img v-if="Number(cardInfo.percentMoney) >= 0" src="@/assets/Index/up.png" style="width:8px;height:13px;vertical-align:middle;margin-right:4px;" alt=""/>
            <img v-else src="@/assets/Index/down.png" style="width:8px;height:13px;vertical-align:middle;margin-right:4px;" alt=""/>
            <span>{{ cardInfo.percentMoney }}%</span>
            <span style="margin-left:8px;">同比</span>
          </p>
        </div>
        <div class="income-right">
          <h2>本周订单数</h2>
          <p>
            <span class="money">{{ cardInfo.currentAmount || 0 }}</span>
            <span class="company">单</span>
          </p>
          <p style="margin-top: 4px; margin-left: 40px; font-size: 12px; color: #fff;">
            <img v-if="Number(cardInfo.percent) >= 0" src="@/assets/Index/up.png" style="width:8px;height:13px;vertical-align:middle;margin-right:4px;" alt=""/>
            <img v-else src="@/assets/Index/down.png" style="width:8px;height:13px;vertical-align:middle;margin-right:4px;" alt=""/>
            <span>{{ cardInfo.percent }}%</span>
            <span style="margin-left:8px;">同比</span>
          </p>
        </div>
      </div>
      <img class="img-bottom" src="@/assets/Index/light-red-Shading.png" alt="" />
    </div>
  </div>
</template>

<script lang="tsx">
import { Component, Vue } from 'vue-property-decorator'
// getWeekStartDate ??2021-02-21
import { startToday, endToday } from '@/utils/formValidate'
import Cookies from 'js-cookie'
import Moment from 'moment'
import { CardInfo, HomeCardRes } from '@/types/home/HomeCard'
import { getReportOrderAmount, getReportOrderCount, getReportAmountInfo, getRerportOrderCountInfo } from '@/api/index.ts'

@Component
export default class HomeCard extends Vue {
  static componentName = 'HomeCard'
  private cardInfo: CardInfo = {
    dayMoney: '',
    weekMoney: '',
    percentMoney: '',
    dayOrderNumber: '',
    currentAmount: '',
    percent: ''
  }
  private getUserInfo = JSON.parse(Cookies.get('setUserInfo'))

  created () {
    this.getReportOrderAmount()
    this.getReportOrderAmountWeek()
  }

  get newDayMoney () {
    return Number(this.cardInfo.dayMoney) / 100 > 10000 ? (Number(this.cardInfo.dayMoney) / 100 / 10000).toFixed(2) : Number(this.cardInfo.dayMoney) / 100
  }

  get newWeekMoney () {
    return Number(this.cardInfo.weekMoney) / 100 > 10000 ? (Number(this.cardInfo.weekMoney) / 100 / 10000).toFixed(2) : Number(this.cardInfo.weekMoney) / 100
  }

  // ??????????????
  getReportOrderAmount () {
    const params = {
      partnerId: this.getUserInfo.userId,
      start: startToday(),
      end: endToday()
    }

    // ????????
    Promise.all([ getReportOrderAmount(params), getReportOrderCount(params) ]).then(res => {
      if (res && res !== null) {
        this.cardInfo = {
          ...this.cardInfo,
          dayMoney: res[0] ? res[0] : '',
          dayOrderNumber: res[1] ? res[1] : ''
        } as CardInfo
      }
    })
  }

  // ??????????????
  getReportOrderAmountWeek () {
    const params = {
      id: this.getUserInfo.userId,
      weekStartDate: Moment().startOf('week').format('YYYY-MM-DD HH:mm:ss'),
      startToday
    } as {
      id: string;
      startToday: Function;
      weekStartDate: string;
    }
    
    Promise.all([ getReportAmountInfo(params), getRerportOrderCountInfo(params) ]).then(res => {
      if (res && res !== null) {
        console.log(res)
        this.cardInfo = {
          ...this.cardInfo,
          weekMoney: res[0] ? (res[0] as HomeCardRes).currentAmount : '',
          percentMoney: res[0] ? (res[0] as HomeCardRes).percent : '',
          currentAmount: res[1] ? (res[1] as HomeCardRes).currentAmount : '',
          percent: res[1] ? (res[1] as HomeCardRes).percent : ''
        }
      }
    })
  }
}
</script>

<style lang="scss" scoped>
  // ????
  .home-card {
    width: 390px;
    height: 100%;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
    // ??/??????
    .card-top {
      width: 100%;
      height: 178px;
      background: linear-gradient(166deg,rgba(255,144,144,1) 5%, rgba(255,87,87,1) 98%);
      // background-color: #ffffff;
      box-shadow: 0px 3px 24px 0px rgba(0,0,0,0.15);
    }
    .card-top, .card-bottom {
      overflow: hidden;
      position: relative;
      .img-top {
        position: absolute;
        top: 0;
        left: 0;
        width: 142px;
      }
      .img-bottom {
        position: absolute;
        right: 0;
        bottom: 0;
        width: 122px;
      }
      // ?????????card
      .income {
        margin-top: 26px;
        width: 100%;
        height: 80px;
        display: flex;
        .income-left, .income-right {
          flex: 1;
          h2 {
            margin: 0;
            font-size: 14px;
            font-family: PingFangSC, PingFangSC-Regular;
            font-weight: 400;
            color: #ffffff;
            margin-left: 40px;
          }
          p {
            margin: 0;
            margin-top: 10px;
            margin-left: 40px;
            .money {
              font-size: 30px;
              font-family: PingFangSC, PingFangSC-Semibold;
              font-weight: 600;
              color: #ffffff;
            }
            .company {
              margin-left: 8px;
              font-size: 14px;
              font-family: PingFangSC, PingFangSC-Regular;
              font-weight: 400;
              color: #ffffff;
            }
          }
        }
        .income-right {
          flex: 1;
        }
      }
      .percent {
        width: 100%;
        height: 40px;
        margin-top: 15px;
        // margin-left: 28px;
        // ????????????
        padding-left: 40px;
        box-sizing: border-box;
        overflow: hidden;
        h3 {
          margin: 0;
          img {
            width: 8px;
            height: 13px;
            vertical-align: middle;
            margin-right: 4px;
            margin-bottom: 2px;
          }
          .percent-span {
            font-size: 14px;
            font-family: PingFangSC, PingFangSC-Semibold;
            font-weight: 400;
            color: #ffffff;
            display: inline-block;
            padding-top: 10px;
          }
          .second-span {
            font-size: 14px;
            font-family: PingFangSC, PingFangSC-Regular;
            font-weight: 400;
            text-align: left;
            color: #ffffff;
            margin-left: 25px;
          }
        }
      }
    }
    // ??/??????
    .card-bottom {
      position: relative;
      width: 100%;
      height: 178px;
      // background: linear-gradient(166deg,#3b447b 5%, #2e3564 36%, #191e41 98%);
      // background: linear-gradient(166deg,#3b447b 5%, #2e3564 36%, #2e3564 98%);
      background: linear-gradient(166deg, #8596F6, #4849CD 100%);
      box-shadow: 0px 3px 24px 0px rgba(0,0,0,0.15);
    }

    ::v-deep .iconfont {
      color: #fff;
    }
  }
</style>
