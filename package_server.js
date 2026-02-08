import { execSync } from 'child_process';
import fs from 'fs';
import path from 'path';
import { fileURLToPath } from 'url';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

const OUTPUT_NAME = 'antigravity-bridge.exe';
const DIST_DIR = path.join(__dirname, 'dist');
const BLOB_NAME = 'sea-prep.blob';

async function run() {
    try {
        console.log('📦 Starting Standalone Packaging...');

        // 1. Bundle server.js and its dependencies
        console.log('   - Bundling server.js using ncc...');
        if (!fs.existsSync(DIST_DIR)) fs.mkdirSync(DIST_DIR);
        execSync('npx ncc build server.js -o dist --minify', { stdio: 'inherit' });

        // 2. Generate SEA blob
        console.log('   - Generating SEA blob...');
        if (fs.existsSync(BLOB_NAME)) fs.unlinkSync(BLOB_NAME);
        execSync('node --experimental-sea-config sea-config.json', { stdio: 'inherit' });

        // 3. Copy Node.js executable
        console.log('   - Copying Node.exe...');
        const nodePath = process.execPath;
        const outputPath = path.join(__dirname, OUTPUT_NAME);
        fs.copyFileSync(nodePath, outputPath);

        // 4. Inject blob into the copy
        console.log('   - Injecting blob...');
        // Note: The fuse hash is constant for Node.js SEA
        const fuse = 'NODE_SEA_FUSE_fce680ab2cc467b6e072b8b5df1996b2';
        execSync(`npx postject ${OUTPUT_NAME} NODE_SEA_BLOB ${BLOB_NAME} --sentinel-fuse ${fuse}`, { stdio: 'inherit', shell: true });

        // 5. Cleanup
        console.log('   - Cleaning up...');
        if (fs.existsSync(BLOB_NAME)) fs.unlinkSync(BLOB_NAME);

        console.log(`\n✅ Standalone executable created: ${OUTPUT_NAME}`);
        console.log(`🚀 You can now run ${OUTPUT_NAME} on any machine without Node.js installed!`);

    } catch (err) {
        console.error('\n❌ Packaging failed:', err.message);
        process.exit(1);
    }
}

run();
