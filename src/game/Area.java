package game;

import java.util.Map;
import java.util.HashMap;

import graphics.*;
import graphics.models.*;
import graphics.lights.*;
import graphics.gui.*;

import game.two.*;
import game.three.*;

public abstract class Area
{
	EntityList enemies;
	EntityList projectiles;
	EntityList playerProjectiles;
}