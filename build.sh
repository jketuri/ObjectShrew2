set -e
pushd .
ant clean-all
ant deploy-all
popd