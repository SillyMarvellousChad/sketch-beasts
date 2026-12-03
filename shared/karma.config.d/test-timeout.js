// Browser tests (JS and Wasm) run with Karma and Mocha, which fail any test that takes
// longer than 2 seconds by default. The learning tests simulate dozens of 4-second
// attempts, which takes a few seconds in a browser, so allow up to 10 seconds per test.
config.set({
    client: Object.assign({}, config.client, {
        mocha: Object.assign({}, (config.client || {}).mocha, { timeout: 10000 }),
    }),
});
