export {}

declare module 'pinia' {
  interface DefineStoreOptionsBase<S, Store> {
    persist?: import('pinia-plugin-persist').PersistOptions
  }
}
