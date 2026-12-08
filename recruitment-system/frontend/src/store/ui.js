import { defineStore } from 'pinia'

export const useUiStore = defineStore('ui', {
  state: () => ({
    active: '',
  }),
  actions: {
    setActive(key) {
      this.active = key
    },
  },
})
