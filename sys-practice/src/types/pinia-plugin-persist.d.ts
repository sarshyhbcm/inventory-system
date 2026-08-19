declare module 'pinia-plugin-persist' {
  export interface PersistStrategy {
    key?: string
    storage?: Storage
    paths?: string[]
  }

  export interface PersistOptions {
    enabled: true
    strategies?: PersistStrategy[]
  }

  export default function piniaPersist(context: import('pinia').PiniaPluginContext): void
}
