<template>
  <el-dialog
    width="630px"
    title="修改商圈"
    :visible.sync="syncDialogVisible"
    :close-on-click-modal="false"
    :close-on-press-escape="false"
    @open="open"
  >
    <el-form
      ref="form"
      :model="form"
      :rules="rules"
      :label-width="formLabelWidth"
    >
      <el-form-item
        label="商圈名称："
        prop="name"
      >
        <el-input
          v-model="form.name"
          autocomplete="off"
          placeholder="请输入"
          maxlength="15"
          show-word-limit
        />
      </el-form-item>
    </el-form>
    <div
      slot="footer"
      class="dialog-footer"
    >
      <secondary-button @handleClick="syncDialogVisible = false">
        <template v-slot>取消</template>
      </secondary-button>
      <primary-button1 @handleClick="ensureDialog">
        <template v-slot>确认</template>
      </primary-button1>
    </div>
  </el-dialog>
</template>

<script lang="ts">
import { Component, Vue, PropSync, Prop } from 'vue-property-decorator'
import { ElForm } from 'element-ui/types/form'
import PrimaryButton1 from '@/components/buttons/primary-button1.vue'
import SecondaryButton from '@/components/buttons/secondary-button.vue'
import { defaultBusinessTypeModelView, editBusinessType } from '@/api/business-types'
import { BusinessType, BusinessTypeModelView } from '@/entity/business-type'
import { defaultFormLabelWidth } from '@/utils'

@Component({
  name: 'BusinessTypeEditDialog',
  components: { PrimaryButton1, SecondaryButton }
})
export default class extends Vue {
  @PropSync('dialogVisible', { type: Boolean, default: false })
  private syncDialogVisible!: boolean

  @Prop({ type: Object }) private readonly businessType!: BusinessType

  private formLabelWidth = defaultFormLabelWidth
  private form: BusinessTypeModelView = { ...defaultBusinessTypeModelView }

  private rules: object = {
    name: [{ required: true, message: '请输入', trigger: 'change' }]
  }

  private open() {
    this.form = { name: this.businessType.name }
  }

  private async ensureDialog() {
    try {
      await (this.$refs['form'] as ElForm).validate()
      await editBusinessType(this.businessType.id, this.form)
      this.syncDialogVisible = false
      this.$emit('refreshList')
    } catch (err) {
      console.log('err: ' + err)
    }
  }
}
</script>
