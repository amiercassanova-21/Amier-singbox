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
	}

	dir := externalAssetsPath
	dstName := dir + name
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
	} else if useOfficialAssets {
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
