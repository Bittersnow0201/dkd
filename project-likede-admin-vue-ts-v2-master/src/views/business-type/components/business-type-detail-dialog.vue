<template>
  <el-dialog
    width="630px"
    title="商圈详情"
    :visible.sync="syncDialogVisible"
    :close-on-click-modal="false"
    :close-on-press-escape="false"
    @open="open"
  >
    <el-form
      :model="businessType"
      :label-width="formLabelWidth"
    >
      <el-form-item label="商圈名称：">
        {{ businessType.name }}
      </el-form-item>
      <el-form-item label="包含点位：">
        <el-table
          v-loading="listLoading"
          :data="listData.currentPageRecords"
          fit
          highlight-current-row
          style="width: 100%"
          :header-cell-style="{'padding': '10px 0 9px', 'background': '#F3F6FB', 'font-weight': '500', 'text-align': 'left', 'color': '#666666'}"
          :cell-style="{'padding': '6px 0', 'text-align': 'left', 'color': '#666666'}"
        >
          <el-table-column
            width="80"
            align="center"
            label="序号"
          >
            <template slot-scope="scope">
              <span>{{ (listQuery.pageIndex - 1) * listQuery.pageSize + scope.$index + 1 }}</span>
            </template>
          </el-table-column>
          <el-table-column
            align="center"
            label="点位名称"
          >
            <template slot-scope="scope">
              <span>{{ scope.row.name }}</span>
            </template>
          </el-table-column>
          <el-table-column
            align="center"
            label="设备数量"
          >
            <template slot-scope="scope">
              <span>{{ scope.row.vmCount }}</span>
            </template>
          </el-table-column>
        </el-table>

        <pagination
          :total="parseInt(listData.totalCount, 10)"
          :page.sync="listQuery.pageIndex"
          :limit.sync="listQuery.pageSize"
          @pagination="searchNode"
        />
      </el-form-item>
    </el-form>
  </el-dialog>
</template>

<script lang="ts">
import { Component, Vue, PropSync, Prop } from 'vue-property-decorator'
import Pagination from '@/components/pagination/index.vue'
import { defaultPage, Page } from '@/entity/page'
import { BusinessType } from '@/entity/business-type'
import { Nodes, NodePageModelView } from '@/entity/node'
import { defaultNodePageModelView, searchNode } from '@/api/nodes'
import { defaultFormLabelWidth } from '@/utils'

@Component({
  name: 'BusinessTypeDetailDialog',
  components: { Pagination }
})
export default class extends Vue {
  @PropSync('dialogVisible', { type: Boolean, default: false })
  private syncDialogVisible!: boolean

  @Prop({ type: Object })
  private readonly businessType!: BusinessType

  private formLabelWidth = defaultFormLabelWidth
  private listData: Page<Nodes> = { ...defaultPage }
  private listLoading = false
  private listQuery: NodePageModelView = { ...defaultNodePageModelView }

  private open() {
    this.listQuery = {
      ...defaultNodePageModelView,
      businessId: this.businessType.id
    }
    this.searchNode()
  }

  private async searchNode() {
    this.listLoading = true
    try {
      const { data } = await searchNode(this.listQuery)
      this.listData = data
    } catch (err) {
      console.log('searchNode err: ' + err)
    } finally {
      this.listLoading = false
    }
  }
}
</script>
