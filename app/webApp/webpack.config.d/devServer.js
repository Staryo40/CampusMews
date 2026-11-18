// the dev server takes 8081 and forwards API and image calls to the Ktor server on 8080
config.devServer = Object.assign({}, config.devServer, {
    port: 8081,
    proxy: [{ context: ["/api", "/images"], target: "http://localhost:8080" }],
});
