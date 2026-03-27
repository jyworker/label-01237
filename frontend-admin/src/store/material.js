import { defineStore } from 'pinia'
import { ref } from 'vue'
import { materialApi } from '../api'

export const useMaterialStore = defineStore('material', () => {
  const materials = ref([])
  const loading = ref(false)

  const fetchMaterials = async () => {
    loading.value = true
    try {
      const res = await materialApi.list()
      materials.value = res.data || []
    } finally {
      loading.value = false
    }
  }

  const addMaterial = async (data) => {
    await materialApi.add(data)
    await fetchMaterials()
  }

  const updateMaterial = async (data) => {
    await materialApi.update(data)
    await fetchMaterials()
  }

  const deleteMaterial = async (id) => {
    await materialApi.delete(id)
    await fetchMaterials()
  }

  return { materials, loading, fetchMaterials, addMaterial, updateMaterial, deleteMaterial }
})
