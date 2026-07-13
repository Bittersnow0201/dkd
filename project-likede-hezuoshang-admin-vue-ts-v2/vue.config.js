// eslint-disable-next-line @typescript-eslint/no-var-requires
const devServer = require('./utils/devServer')
const sass = require('sass')

const outputDir = 'dist'

module.exports = {
  publicPath: process.env.NODE_ENV !== 'production' ? '/' : './',
  productionSourceMap: false,
  outputDir,
  devServer,
  css: {
    loaderOptions: {
      scss: {
        implementation: sass
      },
      sass: {
        implementation: sass
      }
    }
  },
  transpileDependencies: [
    'vue-echarts'
  ],
  chainWebpack: config => {
    const obj = {
      'echarts/lib/echarts': 'echarts'
    }
    if (process.env.NODE_ENV === 'production') {
      obj.vue = 'Vue'
      obj['element-ui'] = 'ELEMENT'
    }
    config
    .externals(obj)
  }
}