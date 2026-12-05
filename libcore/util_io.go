package libcore

import (
	"archive/tar"
	"compress/gzip"
	"io"
	"os"
	"path/filepath"
	"strings"

	"github.com/sagernet/sing/common"
	E "github.com/sagernet/sing/common/exceptions"
)

func UntarGz(archive string, path string) (err error) {
	file, err := os.Open(archive)
	if err != nil {
		return err
	}
	defer func() {
		err = E.Errors(err, common.Close(file))
	}()

	gzr, err := gzip.NewReader(file)
	if err != nil {
		return err
	}
	defer func() {
		err = E.Errors(err, common.Close(gzr))
	}()

	tr := tar.NewReader(gzr)

	err = os.MkdirAll(path, os.ModePerm)
	if err != nil {
		return err
	}

	for {
		header, err := tr.Next()
		if err == io.EOF {
			break
		}
		if err != nil {
			return err
		}

		name := filepath.Clean(header.Name)
		if name == "." {
			continue
		}
		target := filepath.Join(path, name)

		cleanPath := filepath.Clean(path) + string(os.PathSeparator)
		cleanTarget := filepath.Clean(target)
		if !strings.HasPrefix(cleanTarget, cleanPath) {
			return E.New("invalid tar entry path: ", header.Name)
		}

		switch header.Typeflag {
		case tar.TypeDir:
			err = os.MkdirAll(cleanTarget, os.FileMode(header.Mode))
			if err != nil {
				return err
			}

		case tar.TypeReg:
			err = os.MkdirAll(filepath.Dir(cleanTarget), os.ModePerm)
			if err != nil {
				return err
			}

			outFile, err := os.OpenFile(
				cleanTarget,
				os.O_CREATE|os.O_WRONLY|os.O_TRUNC,
				os.FileMode(header.Mode),
			)
			if err != nil {
				return err
			}

			var errs error
			_, err = io.Copy(outFile, tr)
			errs = E.Errors(errs, err)
			errs = E.Errors(errs, outFile.Close())
			if errs != nil {
				return errs
			}
		}
	}

	return nil
}

// UnpackSrsTarGz extracts all *.srs regular files from a .tgz/.tar.gz archive
// flat into destDir (stripping any leading archive directory and ignoring PAX headers).
func UnpackSrsTarGz(archive string, destDir string) (err error) {
	file, err := os.Open(archive)
	if err != nil {
		return err
	}
	defer func() {
		err = E.Errors(err, common.Close(file))
	}()

	gzr, err := gzip.NewReader(file)
	if err != nil {
		return err
	}
	defer func() {
		err = E.Errors(err, common.Close(gzr))
	}()

	tr := tar.NewReader(gzr)

	if err = os.MkdirAll(destDir, 0o755); err != nil {
		return err
	}

	for {
		header, err := tr.Next()
		if err == io.EOF {
			break
		}
		if err != nil {
			return err
		}
		if header.Typeflag != tar.TypeReg {
			continue
		}
		base := filepath.Base(header.Name)
		if base == "." || base == "/" || !strings.HasSuffix(strings.ToLower(base), ".srs") {
			continue
		}
		target := filepath.Join(destDir, base)
		outFile, err := os.OpenFile(target, os.O_CREATE|os.O_WRONLY|os.O_TRUNC, 0o644)
		if err != nil {
			return err
		}
		var errs error
		_, err = io.Copy(outFile, tr)
		errs = E.Errors(errs, err)
		errs = E.Errors(errs, outFile.Close())
		if errs != nil {
			return errs
		}
	}

	return nil
}
