<style lang="scss" scoped>
  .title-index {
    width: 100%;
    height: 48px;
    border-radius: 10px;
    .month {
      width: 100%;
      display: flex;
      .title-info {
        width: 200px;
        img {
          width: 60px;
          vertical-align: middle;
        }
        h3 {
          margin: 0;
          display: inline-block;
          position: absolute;
          left: 2%;
          top: 20px;
          font-size: 16px;
          font-family: PingFangSC, PingFangSC-Medium;
          font-weight: 500;
          text-align: left;
          color: #ffffff;
        }
      }
      
      .right-info {
        text-align: right;
        flex: 1;
        margin-top: 10px;
        ul {
          display: inline-block;
          margin: 0;
          li {
            height: 18px;
            line-height: 18px;
            font-size: 14px;
            cursor: pointer;
            display:inline-block;
            text-align: center;
            color: #94a1cb;
            padding: 4px 12px;
          }
          li:last-child {
            margin-left: 16px;
          }
          .active {
            height: 18px;
            line-height: 18px;
            text-align: center;
            color: #ffffff;
            background: #282d5c;
            border-radius: 14px;
            padding: 4px 12px;
          }
        }
        .date-picker {
          margin-left: 20px;
          display: inline-block;
        }
      }
    }

    ::v-deep .el-input__inner {
      // background: #2c3260;
      background: #282d5c;
      // border: 1px solid #727cad;
      border: none;
    }
    ::v-deep .el-date-editor .el-range-input {
      // background: #2c3260;
      background: #282d5c;
    }
    .date-picker {
      flex: 1;
      line-height: 48px;
      ::v-deep .el-date-editor--daterange.el-input, .el-date-editor--daterange.el-input__inner, .el-date-editor--timerange.el-input, .el-date-editor--timerange.el-input__inner {
        width: 300px;
        border-radius: 40px;
      }
    }

    // ::v-deep .el-date-range-picker  {
    //   left: 1247px!important;
    // }

    // 日期选择器中间横线颜色
    ::v-deep .el-range-editor--small .el-range-separator {
      line-height: 26px;
      color: #bec7e7;
    }

    ::v-deep .el-date-editor .el-range__icon {
      margin-left: 5px;
    }
  }
</style>
