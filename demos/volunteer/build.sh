#!/bin/bash
ant clean
pushd ../..
ant clean
ant
popd
ant deploy
