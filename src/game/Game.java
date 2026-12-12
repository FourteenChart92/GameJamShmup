package game;

import graphics.*;
import graphics.models.*;
import graphics.lights.*;
import graphics.gui.*;

import audio.*;

import game.Area.State;
import game.two.*;
import game.three.*;

/*
	This class exists to store important objects to be referenced by any other objects (but it's incomplete (obviously))
	Ex: the current Scene, the current Area, the Player(s), the Audio (does not yet exist)
*/

public class Game
{
	static Scene scene;
	static Area area;
	static AudioMedium audio;
	static Player player;
	
	public static Scene scene()
	{
		return scene;
	}
	
	public static Area area()
	{
		return area;
	}
	
	public static EntityList ships()
	{
		return area.ships;
	}
	
	public static EntityList projectiles()
	{
		return area.projectiles;
	}
	
	public static EntityList playerProjectiles()
	{
		return area.playerProjectiles;
	}
	
	public static State state()
	{
		return area.state;
	}
	
	public static Decoder decoder()
	{
		return scene.decoder;
	}
	
	public static AudioMedium audio()
	{
		return audio;
	}
	
	public static Camera camera()
	{
		return scene.camera;
	}
	
	public static Player player()
	{
		return player;
	}
	
	public static float scroll()
	{
		return area.scroll;
	}
	
	public static float scrollSpeed()
	{
		return area.scrollSpeed;
	}
	
	
	public static void setScene(Scene sscene)
	{
		scene = sscene;
	}
	
	public static void setArea(Area aarea)
	{
		area = aarea;
	}
	
	public static void setAudio(AudioMedium aaudio)
	{
		audio = aaudio;
	}
	
	public static void setPlayer(Player pplayer)
	{
		player = pplayer;
	}
}