# Made by tools/convert.js from the game code. Change the game there, not here.
class_name Stations
extends RefCounted


static func setup():
	pass

static func makeStation(def = null):
	if (def.get("kind") == "cook"):
		return CookStation.new(def)
	if (def.get("kind") == "source"):
		return SourceStation.new(def)
	return TrashStation.new(def)

