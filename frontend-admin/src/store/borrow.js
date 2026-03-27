import { defineStore } from 'pinia'
import { ref } from 'vue'
import { borrowApi } from '../api'

export const useBorrowStore = defineStore('borrow', () => {
  const borrows = ref([])
  const loading = ref(false)

  const fetchBorrows = async () => {
    loading.value = true
    try {
      const res = await borrowApi.list()
      borrows.value = res.data || []
    } finally {
      loading.value = false
    }
  }

  const createBorrow = async (data) => {
    await borrowApi.create(data)
    await fetchBorrows()
  }

  return { borrows, loading, fetchBorrows, createBorrow }
})
