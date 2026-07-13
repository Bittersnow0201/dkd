<template>
  <div class="app-container">
    <div class="search">
      <el-form
        :inline="true"
        :model="listQuery"
        size="medium"
      >
        <el-form-item label="商圈搜索：">
          <el-input
            v-model="listQuery.name"
            placeholder="请输入"
            clearable
            @input="resetPageIndex"
          />
        </el-form-item>
        <el-form-item>
          <primary-button2 @handleClick="searchBusinessType">
            <template v-slot>
              <svg-icon name="search" />&nbsp;&nbsp;查询
            </template>
          </primary-button2>
        </el-form-item>
      </el-form>
    </div>

    <div class="result">
      <el-row
        type="flex"
        class="operation"
      >
        <primary-button1 @handleClick="openCreateDialog">
          <template v-slot>
            <svg-icon name="create" />&nbsp;&nbsp;新建
          </template>
        </primary-button1>
      </el-row>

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
          label="商圈名称"
        >
          <template slot-scope="scope">
            <span>{{ scope.row.name }}</span>
          </template>
        </el-table-column>
        <el-table-column
          align="center"
          label="点位数"
        >
          <template slot-scope="scope">
            <span>{{ scope.row.nodeCount }}</span>
          </template>
        </el-table-column>
        <el-table-column
          label="操作"
          width="240"
          align="center"
        >
          <template slot-scope="scope">
            <primary-text-button @handleClick="openDetailDialog(scope.row)">
              <template v-slot>
                查看详情
              </template>
            </primary-text-button>
            <primary-text-button @handleClick="openEditDialog(scope.row)">
              <template v-slot>
                修改
              </template>
            </primary-text-button>
            <danger-text-button @handleClick="openRemoveConfirm(scope.row.id)" />
          </template>
        </el-table-column>
      </el-table>

      <pagination
        :total="parseInt(listData.totalCount, 10)"
        :page.sync="listQuery.pageIndex"
        :limit.sync="listQuery.pageSize"
        @pagination="searchBusinessType"
      />
    </div>

    <business-type-create-dialog
      :dialog-visible.sync="createDialogVisible"
      @refreshList="searchBusinessType"
    />

    <business-type-edit-dialog
      :dialog-visible.sync="editDialogVisible"
      :business-type="businessType"
      @refreshList="searchBusinessType"
    />

    <business-type-detail-dialog
      :dialog-visible.sync="detailDialogVisible"
      :business-type="businessType"
    />
  </div>
</template>

<script lang="ts">
import { Component } from 'vue-property-decorator'
import { mixins } from 'vue-class-component'
import MixinTools from '@/utils/mixins.vue'
import Pagination from '@/components/pagination/index.vue'
import PrimaryButton2 from '@/components/buttons/primary-button2.vue'
import PrimaryButton1 from '@/components/buttons/primary-button1.vue'
import PrimaryTextButton from '@/components/buttons/primary-text-button.vue'
import DangerTextButton from '@/components/buttons/danger-text-button.vue'
import BusinessTypeCreateDialog from './components/business-type-create-dialog.vue'
import BusinessTypeEditDialog from './components/business-type-edit-dialog.vue'
import BusinessTypeDetailDialog from './components/business-type-detail-dialog.vue'
import { defaultPage, Page } from '@/entity/page'
import { BusinessType, BusinessTypePageModelView } from '@/entity/business-type'
import {
  defaultBusinessType,
  defaultBusinessTypePageModelView,
  removeBusinessType,
  searchBusinessType
} from '@/api/business-types'

@Component({
  name: 'BusinessTypeList',
  components: {
    Pagination,
    PrimaryButton2,
    PrimaryButton1,
    PrimaryTextButton,
    DangerTextButton,
    BusinessTypeCreateDialog,
    BusinessTypeEditDialog,
    BusinessTypeDetailDialog
  }
})
export default class extends mixins(MixinTools) {
  private listData: Page<BusinessType> = { ...defaultPage }
  private listLoading = false
  private listQuery: BusinessTypePageModelView = { ...defaultBusinessTypePageModelView }
  private createDialogVisible = false
  private editDialogVisible = false
  private detailDialogVisible = false
  private businessType: BusinessType = { ...defaultBusinessType }

  created() {
    this.searchBusinessType()
  }

  private async searchBusinessType() {
    this.listLoading = true
    try {
      this.listQuery.name = this.listQuery.name || undefined
      const { data } = await searchBusinessType(this.listQuery)
      this.listData = data
    } catch (err) {
      console.log('searchBusinessType err: ' + err)
    } finally {
      this.listLoading = false
    }
  }

  private resetPageIndex() {
    this.listQuery.pageIndex = 1
  }

  private openCreateDialog() {
    this.createDialogVisible = true
  }

  private openDetailDialog(businessType: BusinessType) {
    this.businessType = businessType
    this.detailDialogVisible = true
  }

  private openEditDialog(businessType: BusinessType) {
    this.businessType = businessType
    this.editDialogVisible = true
  }

  private async openRemoveConfirm(id: number) {
    try {
      await this.showDeleteConfirm()
      await removeBusinessType(id)
      this.showMessage('删除成功')
      this.searchBusinessType()
    } catch (err) {
      console.log('err: ' + err)
    }
  }
}
</script>
