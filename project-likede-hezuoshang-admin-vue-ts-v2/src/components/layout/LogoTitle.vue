<template>
  <div class="ms-title">
    <img src="@/assets/Common/logo.png" alt="" />
    <el-divider direction="vertical"></el-divider>
    <h3>{{ title }}</h3>
  </div>
</template>

<script lang="tsx">
  import { Component, Vue, Prop } from 'vue-property-decorator'

  @Component
  export default class LogoTitle extends Vue {
    @Prop([String]) title!: string
  }
</script>

<style lang="scss" scoped>
  .ms-title {
    position: relative;
    img {
      vertical-align: middle;
      width: 92px;
      height: 38px;
      padding-right: 6px;
      margin-bottom: 2px;
    }
    h3 {
      margin: 0;
      // margin-top: 10px;
      height: 22px;
      padding-left: 6px;
      font-size: 22px;
      font-weight: 400;
      text-align: left;
      color: #e3e6ff;
      line-height: 22px;
      // letter-spacing: 2px;
      display: inline-block;
      position: absolute;
      top: 40%;
      // transform: translateY(-50%);
    }
    ::v-deep(.el-divider) {
      opacity: 0.35;
      background: #6e7fff;
      margin-bottom: -4px;
    }
  }
</style>