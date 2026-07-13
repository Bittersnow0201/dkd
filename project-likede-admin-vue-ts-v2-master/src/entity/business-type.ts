import { PageModelView } from './page'

export interface BusinessTypePageModelView extends PageModelView {
  /** 商圈名称 */
  name?: string
}

export interface BusinessTypeModelView {
  /** 商圈名称 */
  name: string
}

export interface BusinessType {
  /** 商圈Id */
  id: number
  /** 商圈名称 */
  name: string
  /** 点位数量 */
  nodeCount?: number
}
