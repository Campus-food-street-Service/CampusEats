<template>
  <div class="app-container">
    <el-tabs v-model="activeTab" type="border-card">
      <el-tab-pane label="校区管理" name="campus">
        <el-form :model="campusQuery" ref="campusQueryRef" :inline="true" v-show="showSearch" label-width="80px">
          <el-form-item label="校区名称" prop="campusName">
            <el-input v-model="campusQuery.campusName" placeholder="请输入校区名称" clearable @keyup.enter="handleCampusQuery" />
          </el-form-item>
          <el-form-item label="校区类型" prop="campusType">
            <el-select v-model="campusQuery.campusType" placeholder="请选择校区类型" clearable>
              <el-option v-for="dict in campus_type" :key="dict.value" :label="dict.label" :value="dict.value" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :icon="Search" @click="handleCampusQuery">搜索</el-button>
            <el-button :icon="Refresh" @click="resetCampusQuery">重置</el-button>
          </el-form-item>
        </el-form>

        <el-row :gutter="10" class="mb8">
          <el-col :span="1.5">
            <el-button type="primary" plain :icon="Plus" @click="handleCampusAdd">新增</el-button>
          </el-col>
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getCampusList" />
        </el-row>

        <el-table v-loading="campusLoading" :data="campusList" border @row-click="handleCampusRowClick" highlight-current-row>
          <el-table-column label="校区编号" align="center" prop="campusId" width="100" />
          <el-table-column label="校区名称" align="center" prop="campusName" show-overflow-tooltip />
          <el-table-column label="校区类型" align="center" prop="campusType" width="100">
            <template #default="scope">
              <dict-tag :options="campus_type" :value="scope.row.campusType" />
            </template>
          </el-table-column>
          <el-table-column label="校区地址" align="center" prop="address" show-overflow-tooltip />
          <el-table-column label="联系人" align="center" prop="contactPerson" width="100" />
          <el-table-column label="联系电话" align="center" prop="contactPhone" width="120" />
          <el-table-column label="创建时间" align="center" prop="createTime" width="180" />
          <el-table-column label="操作" align="center" width="180" fixed="right">
            <template #default="scope">
              <el-button type="primary" link :icon="Edit" @click.stop="handleCampusUpdate(scope.row)">修改</el-button>
              <el-button type="primary" link :icon="Delete" style="color: #f56c6c;" @click.stop="handleCampusDelete(scope.row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <pagination
          v-show="campusTotal > 0"
          :total="campusTotal"
          v-model:page="campusQuery.pageNum"
          v-model:limit="campusQuery.pageSize"
          @pagination="getCampusList"
        />
      </el-tab-pane>

      <el-tab-pane label="楼栋管理" name="building">
        <el-form :model="buildingQuery" ref="buildingQueryRef" :inline="true" v-show="showBuildingSearch" label-width="80px">
          <el-form-item label="所属校区" prop="campusId">
            <el-select v-model="buildingQuery.campusId" placeholder="请选择校区" clearable @change="handleBuildingQuery">
              <el-option v-for="c in campusOptions" :key="c.campusId" :label="c.campusName" :value="c.campusId" />
            </el-select>
          </el-form-item>
          <el-form-item label="楼栋名称" prop="buildingName">
            <el-input v-model="buildingQuery.buildingName" placeholder="请输入楼栋名称" clearable @keyup.enter="handleBuildingQuery" />
          </el-form-item>
          <el-form-item label="楼栋类型" prop="buildingType">
            <el-select v-model="buildingQuery.buildingType" placeholder="请选择楼栋类型" clearable>
              <el-option v-for="dict in building_type" :key="dict.value" :label="dict.label" :value="dict.value" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :icon="Search" @click="handleBuildingQuery">搜索</el-button>
            <el-button :icon="Refresh" @click="resetBuildingQuery">重置</el-button>
          </el-form-item>
        </el-form>

        <el-row :gutter="10" class="mb8">
          <el-col :span="1.5">
            <el-button type="primary" plain :icon="Plus" @click="handleBuildingAdd" :disabled="!buildingQuery.campusId">新增</el-button>
          </el-col>
          <right-toolbar v-model:showSearch="showBuildingSearch" @queryTable="getBuildingList" />
        </el-row>

        <el-card class="building-map-card" shadow="never">
          <template #header>
            <div class="map-card-header">
              <span>楼栋地图标记</span>
              <el-tag v-if="currentCampusName" type="success" effect="plain">{{ currentCampusName }}</el-tag>
            </div>
          </template>
          <el-empty v-if="!buildingQuery.campusId" description="请选择校区后在地图上标记楼栋位置" />
          <el-alert
            v-else-if="!amapKey"
            title="未配置高德地图 Key，请在环境变量 VITE_AMAP_KEY 中配置后使用地图标记功能"
            type="warning"
            show-icon
            :closable="false"
          />
          <div v-else>
            <div ref="buildingMapRef" class="building-map"></div>
            <div class="map-toolbar">
              <el-text type="info">点击地图可新增楼栋标记；点击已有标记可编辑楼栋；点击表格“地图标记”后再点地图可更新该楼栋位置。</el-text>
              <el-text v-if="mapPickBuilding" type="primary">正在标记：{{ mapPickBuilding.buildingName }}</el-text>
            </div>
          </div>
        </el-card>

        <el-table v-loading="buildingLoading" :data="buildingList" border>
          <el-table-column label="楼栋编号" align="center" prop="buildingId" width="100" />
          <el-table-column label="楼栋名称" align="center" prop="buildingName" show-overflow-tooltip />
          <el-table-column label="所属校区" align="center" prop="campusName" width="120" />
          <el-table-column label="楼栋类型" align="center" prop="buildingType" width="100">
            <template #default="scope">
              <dict-tag :options="building_type" :value="scope.row.buildingType" />
            </template>
          </el-table-column>
          <el-table-column label="楼层数" align="center" prop="floors" width="80" />
          <el-table-column label="地图坐标" align="center" width="170">
            <template #default="scope">
              <span v-if="hasBuildingPosition(scope.row)">{{ scope.row.longitude }}, {{ scope.row.latitude }}</span>
              <el-tag v-else type="info" effect="plain">未标记</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="备注" align="center" prop="remark" show-overflow-tooltip />
          <el-table-column label="创建时间" align="center" prop="createTime" width="180" />
          <el-table-column label="操作" align="center" width="260" fixed="right">
            <template #default="scope">
              <el-button type="primary" link :icon="Location" @click="handleBuildingMapMark(scope.row)">地图标记</el-button>
              <el-button type="primary" link :icon="Edit" @click="handleBuildingUpdate(scope.row)">修改</el-button>
              <el-button type="primary" link :icon="Delete" style="color: #f56c6c;" @click="handleBuildingDelete(scope.row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <pagination
          v-show="buildingTotal > 0"
          :total="buildingTotal"
          v-model:page="buildingQuery.pageNum"
          v-model:limit="buildingQuery.pageSize"
          @pagination="getBuildingList"
        />
      </el-tab-pane>
    </el-tabs>

    <el-dialog :title="campusDialogTitle" v-model="campusOpen" width="600px" append-to-body>
      <el-form ref="campusFormRef" :model="campusForm" :rules="campusRules" label-width="100px">
        <el-form-item label="校区名称" prop="campusName">
          <el-input v-model="campusForm.campusName" placeholder="请输入校区名称" maxlength="50" />
        </el-form-item>
        <el-form-item label="校区类型" prop="campusType">
          <el-select v-model="campusForm.campusType" placeholder="请选择校区类型">
            <el-option v-for="dict in campus_type" :key="dict.value" :label="dict.label" :value="dict.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="校区地址" prop="address">
          <el-input v-model="campusForm.address" placeholder="请输入校区地址" maxlength="200" />
        </el-form-item>
        <el-form-item label="经度" prop="longitude">
          <el-input v-model="campusForm.longitude" placeholder="请输入经度（选填）" maxlength="20" />
        </el-form-item>
        <el-form-item label="纬度" prop="latitude">
          <el-input v-model="campusForm.latitude" placeholder="请输入纬度（选填）" maxlength="20" />
        </el-form-item>
        <el-form-item label="联系人" prop="contactPerson">
          <el-input v-model="campusForm.contactPerson" placeholder="请输入联系人" maxlength="30" />
        </el-form-item>
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="campusForm.contactPhone" placeholder="请输入联系电话" maxlength="20" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="campusOpen = false">取 消</el-button>
        <el-button type="primary" @click="submitCampusForm">确 定</el-button>
      </template>
    </el-dialog>

    <el-dialog :title="buildingDialogTitle" v-model="buildingOpen" width="600px" append-to-body>
      <el-form ref="buildingFormRef" :model="buildingForm" :rules="buildingRules" label-width="100px">
        <el-form-item label="所属校区" prop="campusId">
          <el-select v-model="buildingForm.campusId" placeholder="请选择校区">
            <el-option v-for="c in campusOptions" :key="c.campusId" :label="c.campusName" :value="c.campusId" />
          </el-select>
        </el-form-item>
        <el-form-item label="楼栋名称" prop="buildingName">
          <el-input v-model="buildingForm.buildingName" placeholder="请输入楼栋名称" maxlength="50" />
        </el-form-item>
        <el-form-item label="楼栋类型" prop="buildingType">
          <el-select v-model="buildingForm.buildingType" placeholder="请选择楼栋类型">
            <el-option v-for="dict in building_type" :key="dict.value" :label="dict.label" :value="dict.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="楼层数" prop="floors">
          <el-input-number v-model="buildingForm.floors" :min="1" :max="99" placeholder="请输入楼层数" />
        </el-form-item>
        <el-form-item label="经度" prop="longitude">
          <el-input v-model="buildingForm.longitude" placeholder="请在地图上点击选择经度" maxlength="20" />
        </el-form-item>
        <el-form-item label="纬度" prop="latitude">
          <el-input v-model="buildingForm.latitude" placeholder="请在地图上点击选择纬度" maxlength="20" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="buildingForm.remark" type="textarea" :rows="3" placeholder="请输入备注" maxlength="500" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="buildingOpen = false">取 消</el-button>
        <el-button type="primary" @click="submitBuildingForm">确 定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="Campus">
import { ref, reactive, computed, onMounted, onBeforeUnmount, nextTick, getCurrentInstance, watch } from 'vue'
import { Search, Refresh, Plus, Edit, Delete, Location } from '@element-plus/icons-vue'
import { listCampus, getCampus, addCampus, updateCampus, deleteCampus } from '@/api/campus/campus'
import { listBuilding, getBuilding, addBuilding, updateBuilding, deleteBuilding } from '@/api/campus/campus'

const { proxy } = getCurrentInstance()
const { campus_type, building_type } = useDict('campus_type', 'building_type')

const activeTab = ref('campus')
const showSearch = ref(true)
const showBuildingSearch = ref(true)
const campusLoading = ref(false)
const buildingLoading = ref(false)
const campusList = ref([])
const campusTotal = ref(0)
const campusOptions = ref([])
const buildingList = ref([])
const buildingTotal = ref(0)
const campusOpen = ref(false)
const campusDialogTitle = ref('')
const buildingOpen = ref(false)
const buildingDialogTitle = ref('')
const buildingMapRef = ref(null)
const mapPickBuilding = ref(null)
const amapKey = import.meta.env.VITE_AMAP_KEY || ''
const amapSecurityCode = import.meta.env.VITE_AMAP_SECURITY_CODE || ''

const campusQueryRef = ref(null)
const buildingQueryRef = ref(null)
const campusFormRef = ref(null)
const buildingFormRef = ref(null)

const campusQuery = reactive({
  pageNum: 1,
  pageSize: 10,
  campusName: '',
  campusType: '',
})

const buildingQuery = reactive({
  pageNum: 1,
  pageSize: 10,
  campusId: '',
  buildingName: '',
  buildingType: '',
})

const campusForm = ref({
  campusId: null,
  campusName: '',
  campusType: '',
  address: '',
  longitude: '',
  latitude: '',
  contactPerson: '',
  contactPhone: '',
})

const campusRules = {
  campusName: [{ required: true, message: '校区名称不能为空', trigger: 'blur' }],
  campusType: [{ required: true, message: '校区类型不能为空', trigger: 'change' }],
  address: [{ required: true, message: '校区地址不能为空', trigger: 'blur' }],
  contactPhone: [{ pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }],
}

const buildingForm = ref({
  buildingId: null,
  campusId: '',
  buildingName: '',
  buildingType: '',
  floors: 1,
  longitude: '',
  latitude: '',
  remark: '',
})

const currentCampusName = computed(() => {
  const campus = campusOptions.value.find(item => item.campusId === buildingQuery.campusId)
  return campus ? campus.campusName : ''
})

let amapInstance = null
let amapLoaderPromise = null
let buildingMarkers = []

function hasBuildingPosition(row) {
  return row.longitude !== null && row.longitude !== undefined && row.longitude !== ''
    && row.latitude !== null && row.latitude !== undefined && row.latitude !== ''
}

function getCampusCenter() {
  const campus = campusOptions.value.find(item => item.campusId === buildingQuery.campusId)
  if (campus?.longitude && campus?.latitude) {
    return [Number(campus.longitude), Number(campus.latitude)]
  }
  const building = buildingList.value.find(item => hasBuildingPosition(item))
  if (building) {
    return [Number(building.longitude), Number(building.latitude)]
  }
  return [116.397428, 39.90923]
}

function loadAMap() {
  if (!amapKey) {
    return Promise.reject(new Error('AMap key is empty'))
  }
  if (window.AMap) {
    return Promise.resolve(window.AMap)
  }
  if (amapLoaderPromise) {
    return amapLoaderPromise
  }
  if (amapSecurityCode) {
    window._AMapSecurityConfig = { securityJsCode: amapSecurityCode }
  }
  amapLoaderPromise = new Promise((resolve, reject) => {
    const script = document.createElement('script')
    script.id = 'campus-amap-jsapi'
    script.src = `https://webapi.amap.com/maps?v=2.0&key=${amapKey}`
    script.onload = () => resolve(window.AMap)
    script.onerror = () => reject(new Error('高德地图加载失败'))
    document.head.appendChild(script)
  })
  return amapLoaderPromise
}

function initBuildingMap() {
  if (!amapKey || !buildingQuery.campusId) {
    return
  }
  nextTick(() => {
    if (!buildingMapRef.value) {
      return
    }
    loadAMap().then(AMap => {
      if (!amapInstance) {
        amapInstance = new AMap.Map(buildingMapRef.value, {
          zoom: 16,
          center: getCampusCenter(),
        })
        amapInstance.on('click', handleMapClick)
      } else {
        amapInstance.setCenter(getCampusCenter())
      }
      renderBuildingMarkers()
    }).catch(() => {
      proxy.$modal.msgError('高德地图加载失败，请检查 VITE_AMAP_KEY 配置')
    })
  })
}

function clearBuildingMarkers() {
  if (amapInstance && buildingMarkers.length) {
    amapInstance.remove(buildingMarkers)
  }
  buildingMarkers = []
}

function renderBuildingMarkers() {
  if (!window.AMap || !amapInstance) {
    return
  }
  clearBuildingMarkers()
  buildingList.value.filter(hasBuildingPosition).forEach(building => {
    const marker = new window.AMap.Marker({
      position: [Number(building.longitude), Number(building.latitude)],
      title: building.buildingName,
      label: {
        content: building.buildingName,
        direction: 'top',
      },
    })
    marker.on('click', () => handleBuildingUpdate(building))
    buildingMarkers.push(marker)
  })
  if (buildingMarkers.length) {
    amapInstance.add(buildingMarkers)
  }
}

function formatCoordinate(value) {
  return Number(value).toFixed(6)
}

function handleMapClick(event) {
  if (!buildingQuery.campusId) {
    proxy.$modal.msgWarning('请先选择校区')
    return
  }
  const longitude = formatCoordinate(event.lnglat.getLng())
  const latitude = formatCoordinate(event.lnglat.getLat())
  if (mapPickBuilding.value) {
    updateBuilding({ ...mapPickBuilding.value, longitude, latitude }).then(() => {
      proxy.$modal.msgSuccess('地图标记已更新')
      mapPickBuilding.value = null
      getBuildingList()
    })
    return
  }
  buildingDialogTitle.value = '新增楼栋标记'
  buildingForm.value = {
    buildingId: null,
    campusId: buildingQuery.campusId,
    buildingName: '',
    buildingType: '',
    floors: 1,
    longitude,
    latitude,
    remark: '',
  }
  buildingOpen.value = true
  nextTick(() => buildingFormRef.value?.clearValidate())
}

const buildingRules = {
  campusId: [{ required: true, message: '所属校区不能为空', trigger: 'change' }],
  buildingName: [{ required: true, message: '楼栋名称不能为空', trigger: 'blur' }],
  buildingType: [{ required: true, message: '楼栋类型不能为空', trigger: 'change' }],
  floors: [{ required: true, message: '楼层数不能为空', trigger: 'blur' }],
}

function loadCampusOptions() {
  listCampus({ pageNum: 1, pageSize: 999 }).then(response => {
    campusOptions.value = response.rows || []
  })
}

function getCampusList() {
  campusLoading.value = true
  listCampus(campusQuery).then(response => {
    campusList.value = response.rows
    campusTotal.value = response.total
  }).finally(() => {
    campusLoading.value = false
  })
}

function handleCampusQuery() {
  campusQuery.pageNum = 1
  getCampusList()
}

function resetCampusQuery() {
  proxy.resetForm('campusQueryRef')
  handleCampusQuery()
}

function handleCampusAdd() {
  campusDialogTitle.value = '新增校区'
  campusForm.value = {
    campusId: null, campusName: '', campusType: '', address: '',
    longitude: '', latitude: '', contactPerson: '', contactPhone: '',
  }
  campusOpen.value = true
  nextTick(() => campusFormRef.value?.clearValidate())
}

function handleCampusUpdate(row) {
  campusDialogTitle.value = '修改校区'
  getCampus(row.campusId).then(response => {
    campusForm.value = response.data
    campusOpen.value = true
    nextTick(() => campusFormRef.value?.clearValidate())
  })
}

function handleCampusDelete(row) {
  proxy.$modal.confirm('确认删除校区「' + row.campusName + '」？').then(() => {
    return deleteCampus(row.campusId)
  }).then(() => {
    proxy.$modal.msgSuccess('删除成功')
    getCampusList()
    loadCampusOptions()
  }).catch(() => {})
}

function submitCampusForm() {
  campusFormRef.value.validate(valid => {
    if (valid) {
      const action = campusForm.value.campusId ? updateCampus : addCampus
      action(campusForm.value).then(() => {
        proxy.$modal.msgSuccess(campusForm.value.campusId ? '修改成功' : '新增成功')
        campusOpen.value = false
        getCampusList()
        loadCampusOptions()
      })
    }
  })
}

function handleCampusRowClick(row) {
  activeTab.value = 'building'
  buildingQuery.campusId = row.campusId
  buildingQuery.pageNum = 1
  getBuildingList()
}

function getBuildingList() {
  if (!buildingQuery.campusId) {
    buildingList.value = []
    buildingTotal.value = 0
    mapPickBuilding.value = null
    clearBuildingMarkers()
    return
  }
  buildingLoading.value = true
  listBuilding(buildingQuery).then(response => {
    buildingList.value = response.rows
    buildingTotal.value = response.total
    initBuildingMap()
  }).finally(() => {
    buildingLoading.value = false
  })
}

function handleBuildingQuery() {
  buildingQuery.pageNum = 1
  getBuildingList()
}

function resetBuildingQuery() {
  proxy.resetForm('buildingQueryRef')
  handleBuildingQuery()
}

function handleBuildingAdd() {
  if (!buildingQuery.campusId) {
    proxy.$modal.msgWarning('请先选择校区')
    return
  }
  buildingDialogTitle.value = '新增楼栋'
  buildingForm.value = {
    buildingId: null, campusId: buildingQuery.campusId,
    buildingName: '', buildingType: '', floors: 1, longitude: '', latitude: '', remark: '',
  }
  buildingOpen.value = true
  nextTick(() => buildingFormRef.value?.clearValidate())
}

function handleBuildingUpdate(row) {
  buildingDialogTitle.value = '修改楼栋'
  getBuilding(row.buildingId).then(response => {
    buildingForm.value = response.data
    buildingOpen.value = true
    nextTick(() => buildingFormRef.value?.clearValidate())
  })
}

function handleBuildingMapMark(row) {
  if (!amapKey) {
    proxy.$modal.msgWarning('请先配置高德地图 Key')
    return
  }
  mapPickBuilding.value = row
  initBuildingMap()
  proxy.$modal.msgSuccess('请在地图上点击选择「' + row.buildingName + '」的位置')
}

function handleBuildingDelete(row) {
  proxy.$modal.confirm('确认删除楼栋「' + row.buildingName + '」？').then(() => {
    return deleteBuilding(row.buildingId)
  }).then(() => {
    proxy.$modal.msgSuccess('删除成功')
    mapPickBuilding.value = null
    getBuildingList()
  }).catch(() => {})
}

function submitBuildingForm() {
  buildingFormRef.value.validate(valid => {
    if (valid) {
      const action = buildingForm.value.buildingId ? updateBuilding : addBuilding
      action(buildingForm.value).then(() => {
        proxy.$modal.msgSuccess(buildingForm.value.buildingId ? '修改成功' : '新增成功')
        buildingOpen.value = false
        getBuildingList()
      })
    }
  })
}

onMounted(() => {
  getCampusList()
  loadCampusOptions()
})

watch(activeTab, value => {
  if (value === 'building') {
    initBuildingMap()
  }
})

onBeforeUnmount(() => {
  clearBuildingMarkers()
  if (amapInstance) {
    amapInstance.destroy()
    amapInstance = null
  }
})
</script>

<style scoped>
.building-map-card {
  margin-bottom: 12px;
}

.map-card-header,
.map-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.building-map {
  width: 100%;
  height: 360px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
}

.map-toolbar {
  margin-top: 8px;
}
</style>
