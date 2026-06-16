<script setup>
import { onLaunch, onShow, onHide } from '@dcloudio/uni-app'

onLaunch(() => {
  console.log('CampusEats launched')
})

onShow(() => {
  console.log('CampusEats shown')
})

onHide(() => {
  console.log('CampusEats hidden')
})
</script>

<style>
page {
  min-height: 100%;
  background: #f7f7f7;
  color: #222;
  font-family: -apple-system, BlinkMacSystemFont, 'Helvetica Neue', Helvetica, Arial, sans-serif;
}

/* H5 uni-input/uni-textarea 内部原生元素高度修复 */
uni-input {
  overflow: visible !important;
}
uni-input .uni-input-wrapper {
  overflow: visible !important;
}
uni-input .uni-input-input,
uni-input input {
  height: 22px !important;
  line-height: 22px !important;
  padding: 0 !important;
  margin: 0 !important;
  overflow: visible !important;
}
uni-textarea {
  overflow: visible !important;
}
uni-textarea .uni-textarea-wrapper,
uni-textarea .uni-textarea-textarea,
uni-textarea textarea {
  height: auto !important;
  min-height: 80px !important;
  overflow: visible !important;
}

/* H5 tabBar 字体放大 */
.uni-tabbar__label {
  font-size: 24rpx !important;
}
.uni-tabbar__icon {
  width: 48rpx !important;
  height: 48rpx !important;
}
</style>
