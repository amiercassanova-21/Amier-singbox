//go:build android

package libcore

import (
	"fmt"
	"io"
	"log"
	"os"
	"path/filepath"
	"strconv"
	"strings"

	"github.com/sagernet/gomobile/asset"
)

func extractAssets() {
	useOfficialAssets := intfNB4A.UseOfficialAssets()

	extract := func(name string) {
		err := extractAssetName(name, useOfficialAssets)
		if err != nil {
			log.Println("Extract", name, "failed:", err)
		}
	}

	extract(geoipAsset)
	extract(geositeAsset)
	extract(metacubexdDstFolder)
}

func hasSrsWithPrefix(geoDir string, prefix string) bool {
	entries, err := os.ReadDir(geoDir)
	if err != nil {
		return false
	}
	for _, entry := range entries {
		if !entry.IsDir() && strings.HasPrefix(entry.Name(), prefix) && strings.HasSuffix(entry.Name(), ".srs") {
			return true
		}
	}
	return false
}

func removeSrsWithPrefix(geoDir string, prefix string) {
	entries, err := os.ReadDir(geoDir)
	if err != nil {
		return
	}
	for _, entry := range entries {
		if !entry.IsDir() && strings.HasPrefix(entry.Name(), prefix) && strings.HasSuffix(entry.Name(), ".srs") {
			_ = os.Remove(filepath.Join(geoDir, entry.Name()))
		}
	}
}

func extractAssetName(name string, useOfficialAssets bool) error {
	replaceable := true
	isSrsPack := false

	var version string
	var apkPrefix string
	switch name {
	case geoipAsset:
		version = geoipVersion
		apkPrefix = apkAssetPrefixSingBox
		isSrsPack = true
	case geositeAsset:
		version = geositeVersion
		apkPrefix = apkAssetPrefixSingBox
		isSrsPack = true
	case metacubexdDstFolder:
		version = metacubexdVersion
		replaceable = false
	}

	var dir string
	if !replaceable {
		dir = internalAssetsPath
	} else {
		dir = externalAssetsPath
	}
	dstName := dir + name
	tmpDstName := dstName + ".tmp"
	geoDir := filepath.Join(externalAssetsPath, geoDirName)

	var localVersion string
	var assetVersion string

	loadAssetVersion := func() error {
		av, err := asset.Open(apkPrefix + version)
		if err != nil {
			return fmt.Errorf("open version in assets: %v", err)
		}
		b, err := io.ReadAll(av)
		av.Close()
		if err != nil {
			return fmt.Errorf("read internal version: %v", err)
		}
		assetVersion = strings.TrimSpace(string(b))
		return nil
	}
	if err := loadAssetVersion(); err != nil {
		return err
	}

	var doExtract bool
	var exists bool
	if isSrsPack {
		exists = hasSrsWithPrefix(geoDir, name+"-")
	} else {
		_, err := os.Stat(dstName)
		exists = err == nil
	}

	if !exists {
		doExtract = true
	} else if useOfficialAssets || !replaceable {
		b, err := os.ReadFile(dir + version)
		if err != nil {
			doExtract = true
			_ = os.RemoveAll(dir + version)
		} else {
			localVersion = strings.TrimSpace(string(b))
			av, err := strconv.ParseUint(assetVersion, 10, 64)
			if err != nil {
				doExtract = assetVersion != localVersion
			} else {
				lv, err := strconv.ParseUint(localVersion, 10, 64)
				doExtract = err != nil || av > lv
			}
		}
	}

	if !doExtract {
		return nil
	}

	extractTarGz := func(f asset.File, outDir string) error {
		tmpTarGzName := tmpDstName + ".tgz"
		err := extractAsset(f, tmpTarGzName)
		if err == nil {
			err = UntarGz(tmpTarGzName, outDir)
			os.Remove(tmpTarGzName)
		}
		if err != nil {
			return fmt.Errorf("extract tgz: %v", err)
		}
		return nil
	}

	if isSrsPack {
		f, err := asset.Open(apkPrefix + name + ".tgz")
		if err != nil {
			return fmt.Errorf("open srs archive %s: %v", name, err)
		}
		tmpTarGzName := filepath.Join(externalAssetsPath, name+".tmp.tgz")
		if err := extractAsset(f, tmpTarGzName); err != nil {
			return fmt.Errorf("stage srs archive %s: %v", name, err)
		}
		removeSrsWithPrefix(geoDir, name+"-")
		err = UnpackSrsTarGz(tmpTarGzName, geoDir)
		_ = os.Remove(tmpTarGzName)
		if err != nil {
			return fmt.Errorf("unpack srs archive %s: %v", name, err)
		}
		// Clean up obsolete .db file if present
		_ = os.Remove(filepath.Join(externalAssetsPath, name+".db"))
	} else if f, err := asset.Open("metacubexd.tgz"); err == nil {
		_ = os.RemoveAll(tmpDstName)
		if err := os.MkdirAll(tmpDstName, 0o755); err != nil {
			return fmt.Errorf("mkdir metacubexd temp dir: %v", err)
		}
		if err := extractTarGz(f, tmpDstName); err != nil {
			_ = os.RemoveAll(tmpDstName)
			return err
		}
		_ = os.RemoveAll(dstName)
		if err := os.Rename(tmpDstName, dstName); err != nil {
			_ = os.RemoveAll(tmpDstName)
			return fmt.Errorf("commit metacubexd: %v", err)
		}
	}

	o, err := os.Create(dir + version)
	if err != nil {
		return fmt.Errorf("create version: %v", err)
	}
	_, err = io.WriteString(o, assetVersion)
	o.Close()
	return err
}

func extractAsset(i asset.File, path string) error {
	defer i.Close()
	o, err := os.Create(path)
	if err != nil {
		return err
	}
	defer o.Close()
	_, err = io.Copy(o, i)
	if err == nil {
		log.Println("Extract >>", path)
	}
	return err
}
