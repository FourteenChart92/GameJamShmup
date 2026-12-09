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
	
	public static Scene getScene()
	{
		return scene;
	}
	
	public static Area getArea()
	{
		return area;
	}
	
	public static State getState()
	{
		return area.state;
	}
	
	public static Decoder getDecoder()
	{
		return scene.decoder;
	}
	
	public static AudioMedium getAudio()
	{
		return audio;
	}
	
	public static void setScene(Scene scene)
	{
		this.scene = scene;
	}
	
	public static void setArea(Area area)
	{
		this.area = area;
	}
	
	public static void setAudio(AudioMedium audio)
	{
		this.audio = audio;
	}
}